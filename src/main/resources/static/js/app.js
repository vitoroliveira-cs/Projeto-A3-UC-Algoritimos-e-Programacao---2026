/* ==========================================================================
   Alerta Vida · script.js
   Organização (cada bloco tem uma responsabilidade):
     1. Configuração        5. Formulários (validação e envio)
     2. Utilitários / DOM   6. Diálogos e notificações
     3. Armazenamento       7. Views (Doador, Instituição, Admin, Requisitos)
     4. Cliente da API      8. Tema, roteador e inicialização
   Contrato da API: ver bloco 4. Erros chegam como {"erro": "mensagem"}.
   ========================================================================== */
'use strict';

(() => {
  /* ======================= 1. CONFIGURAÇÃO ======================= */
  const CONFIG = Object.freeze({
    apiBase: '/api',
    timeoutMs: 15000,
    toastMs: 6000,
    storagePrefix: 'alertavida.',
    bloodTypes: ['A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-'],
    // Mesmas regras do Main.java (IDADE_MINIMA, IDADE_MAXIMA e INTERVALO_MINIMO_DIAS).
    idadeMinima: 16,
    idadeMaxima: 69,
    // SHA-256 da SENHA_ADMIN do Main.java. Guardamos o hash para a senha não aparecer escrita no código do site.
    // Atenção: é só uma trava de tela. Quem protege a API é o servidor, que só aceita conexões deste computador.
    adminSenhaSha256: '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9',
  });

  const ROUTES = Object.freeze({
    inicio: 'Início',
    doador: 'Doador',
    instituicao: 'Instituição',
    admin: 'Administrador',
    regras: 'Requisitos para doar',
  });

  const STATUS = Object.freeze({
    PENDENTE: { label: 'Pendente', pill: 'pill--warn' },
    APROVADA: { label: 'Aprovada', pill: 'pill--ok' },
    REJEITADA: { label: 'Rejeitada', pill: 'pill--danger' },
  });

  /* ======================= 2. UTILITÁRIOS / DOM ======================= */
  const SVG_NS = 'http://www.w3.org/2000/svg';
  const $ = (selector, root = document) => root.querySelector(selector);
  const $$ = (selector, root = document) => [...root.querySelectorAll(selector)];

  /**
   * Cria elementos sem innerHTML: todo texto entra como nó de texto, o que
   * neutraliza injeção de HTML vinda da API.
   */
  function h(tag, props = {}, ...children) {
    const node = document.createElement(tag);
    for (const [key, value] of Object.entries(props)) {
      if (value == null || value === false) continue;
      if (key === 'class') node.className = value;
      else if (key.startsWith('on') && typeof value === 'function') node.addEventListener(key.slice(2).toLowerCase(), value);
      else node.setAttribute(key, value === true ? '' : value);
    }
    node.append(...children.flat().filter((child) => child != null && child !== false));
    return node;
  }

  /** Ícone do sprite SVG definido no index.html. */
  function icon(name, extraClass = '') {
    const svg = document.createElementNS(SVG_NS, 'svg');
    svg.setAttribute('class', `icon ${extraClass}`.trim());
    svg.setAttribute('aria-hidden', 'true');
    const use = document.createElementNS(SVG_NS, 'use');
    use.setAttribute('href', `#icon-${name}`);
    svg.append(use);
    return svg;
  }

  const clamp = (value, min, max) => Math.min(Math.max(value, min), max);
  const plural = (n, one, many) => `${n} ${n === 1 ? one : many}`;
  const initialOf = (text) => (String(text).trim()[0] || '?').toUpperCase();
  const isHttps = (url) => /^https:\/\//i.test(url);

  /** "2026-11-10" -> "10/11/2026". */
  const formatDate = (iso) => (iso ? iso.split('-').reverse().join('/') : '—');

  /** Interpreta "YYYY-MM-DD" no fuso local (new Date(iso) usaria UTC e erraria o dia). */
  const parseISODate = (iso) => {
    const [year, month, day] = iso.split('-').map(Number);
    return new Date(year, month - 1, day);
  };

  const todayISO = () => {
    const now = new Date();
    now.setMinutes(now.getMinutes() - now.getTimezoneOffset());
    return now.toISOString().slice(0, 10);
  };

  const daysBetween = (from, to) => Math.round((to - from) / 86_400_000);

  /** Idade em anos completos, como o Period.between(...).getYears() do Main.java. */
  function ageFrom(iso) {
    if (!iso) return null;
    const [y, m, d] = iso.split('-').map(Number);
    const [ty, tm, td] = todayISO().split('-').map(Number);
    return ty - y - (tm < m || (tm === m && td < d) ? 1 : 0);
  }

  /** Desloca uma data ISO em anos e dias (para os limites de idade do cadastro). */
  function shiftISO(iso, { years = 0, days = 0 }) {
    const date = parseISODate(iso);
    date.setFullYear(date.getFullYear() + years);
    date.setDate(date.getDate() + days);
    const pad = (n) => String(n).padStart(2, '0');
    return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`;
  }

  /** SHA-256 em hexadecimal (Web Crypto, disponível em http://localhost). */
  async function sha256Hex(text) {
    if (!window.crypto?.subtle) throw new Error('Abra o site pelo endereço http://localhost:8080 para entrar como administrador.');
    const buffer = await crypto.subtle.digest('SHA-256', new TextEncoder().encode(text));
    return [...new Uint8Array(buffer)].map((b) => b.toString(16).padStart(2, '0')).join('');
  }

  /** Máscara 00.000.000/0000-00 enquanto digita; o servidor também aceita só dígitos. */
  function maskCnpj(value) {
    return value
      .replace(/\D/g, '')
      .slice(0, 14)
      .replace(/^(\d{2})(\d)/, '$1.$2')
      .replace(/^(\d{2})\.(\d{3})(\d)/, '$1.$2.$3')
      .replace(/\.(\d{3})(\d)/, '.$1/$2')
      .replace(/(\d{4})(\d)/, '$1-$2');
  }

  /** Aguarda o próximo frame para que transições CSS partam do estado inicial. */
  const nextFrame = (callback) => (window.requestAnimationFrame ? window.requestAnimationFrame(callback) : setTimeout(callback, 0));

  /* ======================= 3. ARMAZENAMENTO ======================= */
  /** Storage pode estar bloqueado (modo privado): nunca deixe isso quebrar a página. */
  const storage = {
    get(key, area = 'session') {
      try { return window[`${area}Storage`].getItem(CONFIG.storagePrefix + key); } catch { return null; }
    },
    set(key, value, area = 'session') {
      try { window[`${area}Storage`].setItem(CONFIG.storagePrefix + key, value); } catch { /* ignora */ }
    },
    remove(key, area = 'session') {
      try { window[`${area}Storage`].removeItem(CONFIG.storagePrefix + key); } catch { /* ignora */ }
    },
  };

  /* ======================= 4. CLIENTE DA API ======================= */
  class ApiError extends Error {
    constructor(message, status = 0) {
      super(message);
      this.name = 'ApiError';
      this.status = status;
    }
  }

  /** Única porta de saída HTTP: timeout, JSON, e tradução de falhas em mensagens legíveis. */
  async function request(path, { method = 'GET', body } = {}) {
    const controller = new AbortController();
    const timer = setTimeout(() => controller.abort(), CONFIG.timeoutMs);
    try {
      const response = await fetch(CONFIG.apiBase + path, {
        method,
        headers: body ? { 'Content-Type': 'application/json' } : undefined,
        body: body ? JSON.stringify(body) : undefined,
        signal: controller.signal,
      });
      const text = await response.text();
      let data = null;
      if (text) {
        try { data = JSON.parse(text); } catch { data = null; }
      }
      if (!response.ok) throw new ApiError(data?.erro ?? `Erro inesperado (${response.status}).`, response.status);
      return data;
    } catch (error) {
      if (error instanceof ApiError) throw error;
      if (error.name === 'AbortError') throw new ApiError('O servidor demorou para responder. Tente novamente.');
      throw new ApiError('Não foi possível conectar ao servidor. Confirme se o aplicativo está em execução.');
    } finally {
      clearTimeout(timer);
    }
  }

  const enc = encodeURIComponent;
  const api = Object.freeze({
    donor: {
      create: (data) => request('/doadores', { method: 'POST', body: data }),               // {nome, dataNascimento, cidade, tipoSanguineo} -> {id, nome}
      get: (id) => request(`/doadores/${enc(id)}`),                                          // -> ficha {id, nome, dataNascimento, cidade, tipoSanguineo, ultimaDoacao, podeDoarHoje, proximaDataPermitida}
      update: (id, data) => request(`/doadores/${enc(id)}`, { method: 'PUT', body: data }),   // {nome, cidade, tipoSanguineo} -> ficha
      registerDonation: (id, date) => request(`/doadores/${enc(id)}/ultima-doacao`, { method: 'PUT', body: { data: date } }), // -> ficha
      alerts: (id) => request(`/doadores/${enc(id)}/alertas`),                               // -> [{id, instituicao, local, tipo, link, publicadoEm}]
    },
    institution: {
      create: (data) => request('/instituicoes', { method: 'POST', body: data }),             // {nome, cnpj, tipo: HEMOCENTRO|HOSPITAL, cidade, canalOficial}
      findByCnpj: (cnpj) => request(`/instituicoes/buscar?cnpj=${enc(cnpj)}`),                // -> {id, nome, cnpj, tipo, cidade, canalOficial, status}
      get: (id) => request(`/instituicoes/${enc(id)}`),
      alerts: (id) => request(`/instituicoes/${enc(id)}/alertas`),                           // -> [{id, local, tipo, link, publicadoEm}]
      publish: (id, data) => request(`/instituicoes/${enc(id)}/alertas`, { method: 'POST', body: data }), // {local, tipoSanguineo, link}
    },
    admin: {
      list: (all) => request(`/admin/instituicoes?todas=${all}`),
      approve: (id) => request(`/admin/instituicoes/${enc(id)}/aprovar`, { method: 'POST' }),
      reject: (id) => request(`/admin/instituicoes/${enc(id)}/rejeitar`, { method: 'POST' }),
    },
    rules: () => request('/regras'),                                                         // -> {requisitosBasicos, impedimentosTemporarios, intervalos}
  });

  /* ======================= 5. FORMULÁRIOS ======================= */
  const forms = (() => {
    const tokens = (control) => (control.getAttribute('aria-describedby') || '').split(/\s+/).filter(Boolean);

    /** Mensagens em pt-BR (as nativas variam com o idioma do navegador). */
    function messageFor(control) {
      const v = control.validity;
      if (v.valueMissing) return control.tagName === 'SELECT' ? 'Escolha uma opção.' : 'Preencha este campo.';
      if (v.typeMismatch) return control.type === 'url' ? 'Informe um link válido, começando com https://' : 'Valor inválido.';
      if (v.patternMismatch) return control.dataset.patternMessage || 'Formato inválido.';
      if (v.rangeOverflow && control.dataset.maxMessage) return control.dataset.maxMessage;
      if (v.rangeUnderflow && control.dataset.minMessage) return control.dataset.minMessage;
      if (v.tooShort) return `Use pelo menos ${control.minLength} caracteres.`;
      if (v.tooLong) return `Use no máximo ${control.maxLength} caracteres.`;
      if (v.rangeOverflow && control.type === 'date') return 'A data não pode ser futura.';
      if (v.rangeUnderflow && control.type === 'date') return 'Data muito antiga.';
      if (v.rangeUnderflow) return `O valor mínimo é ${control.min}.`;
      if (v.rangeOverflow) return `O valor máximo é ${control.max}.`;
      return control.validationMessage || 'Valor inválido.';
    }

    function setFieldError(control, message) {
      const field = control.closest('.field');
      if (!field) return;
      const errorId = `${control.id}-error`;
      let slot = document.getElementById(errorId);
      if (message) {
        if (!slot) {
          slot = h('p', { class: 'field__error', id: errorId });
          field.append(slot);
        }
        slot.textContent = message;
        control.setAttribute('aria-invalid', 'true');
        control.setAttribute('aria-describedby', [...new Set([...tokens(control), errorId])].join(' '));
      } else {
        slot?.remove();
        control.removeAttribute('aria-invalid');
        const rest = tokens(control).filter((token) => token !== errorId);
        if (rest.length) control.setAttribute('aria-describedby', rest.join(' '));
        else control.removeAttribute('aria-describedby');
      }
    }

    /** Valida todos os campos, mostra os erros e foca o primeiro inválido. */
    function validate(form) {
      let firstInvalid = null;
      for (const control of form.elements) {
        if (!control.willValidate) continue;
        const valid = control.checkValidity();
        setFieldError(control, valid ? '' : messageFor(control));
        if (!valid && !firstInvalid) firstInvalid = control;
      }
      firstInvalid?.focus();
      return !firstInvalid;
    }

    function errorSlot(form) {
      let slot = $('.form__error', form);
      if (!slot) {
        slot = h('p', { class: 'form__error', role: 'alert', hidden: true });
        const actions = $('.form__actions', form);
        if (actions) actions.before(slot); else form.append(slot);
      }
      return slot;
    }

    function showFormError(form, error) {
      const slot = errorSlot(form);
      if (!(error instanceof ApiError) && !error?.local) console.error(error);
      slot.textContent = error instanceof ApiError || error?.local ? error.message : 'Ocorreu um erro inesperado. Tente novamente.';
      slot.hidden = false;
    }

    function clearFormError(form) {
      errorSlot(form).hidden = true;
    }

    /** Restaura o formulário ao estado inicial (valores, erros e mensagens). */
    function reset(form) {
      form.reset();
      clearFormError(form);
      for (const control of form.elements) if (control.willValidate) setFieldError(control, '');
    }

    function setBusy(button, busy) {
      if (!button) return;
      button.disabled = busy;
      button.classList.toggle('is-loading', busy);
      button.setAttribute('aria-busy', String(busy));
    }

    /** Liga um formulário: valida, trava o botão durante o envio e trata qualquer falha. */
    function bind(form, handler) {
      form.noValidate = true;
      errorSlot(form);
      form.addEventListener('submit', async (event) => {
        event.preventDefault();
        clearFormError(form);
        if (!validate(form)) return;
        const submit = $('[type="submit"]', form);
        setBusy(submit, true);
        try {
          await handler(new FormData(form), form);
        } catch (error) {
          showFormError(form, error);
        } finally {
          setBusy(submit, false);
        }
      });
      form.addEventListener('input', (event) => {
        const control = event.target;
        if (control.matches?.('[aria-invalid="true"]')) setFieldError(control, control.checkValidity() ? '' : messageFor(control));
      });
    }

    /** Botão fora de formulário: executa a ação com tratamento de erro e estado de carregamento. */
    function bindButton(button, action) {
      button.addEventListener('click', async () => {
        setBusy(button, true);
        try {
          await action();
        } catch (error) {
          notify.error(error instanceof ApiError ? error.message : 'Algo deu errado. Tente novamente.');
          if (!(error instanceof ApiError)) console.error(error);
        } finally {
          setBusy(button, false);
        }
      });
      return button;
    }

    return { bind, bindButton, reset, setBusy };
  })();

  /** Alterna entre os formulários "entrar" e "cadastrar" por controle segmentado (radios nativos). */
  function bindAuthSwitch(root) {
    const radios = $$('input[type="radio"]', root);
    const panels = $$('form[data-mode]', root);
    const apply = (focus) => {
      const mode = radios.find((radio) => radio.checked)?.value;
      panels.forEach((panel) => { panel.hidden = panel.dataset.mode !== mode; });
      if (focus) $('input, select', panels.find((panel) => !panel.hidden))?.focus();
    };
    radios.forEach((radio) => radio.addEventListener('change', () => apply(true)));
    apply(false);
  }

  /* ======================= 6. DIÁLOGOS E NOTIFICAÇÕES ======================= */
  const dialogs = {
    open(dialog) {
      if (!dialog.open) dialog.showModal();
      $('input:not([type="hidden"]), select', dialog)?.focus();
    },
    close(dialog) {
      if (dialog.open) dialog.close();
    },
  };

  document.addEventListener('click', (event) => {
    const closer = event.target.closest?.('[data-close-dialog]');
    if (closer) {
      closer.closest('dialog')?.close();
    } else if (event.target instanceof HTMLDialogElement) {
      event.target.close(); // clique no fundo escurecido
    }
  });

  // O evento "close" não borbulha; a captura permite limpar qualquer diálogo ao fechar.
  document.addEventListener('close', (event) => {
    if (event.target instanceof HTMLDialogElement) $$('form', event.target).forEach(forms.reset);
  }, true);

  const notify = (() => {
    const host = $('#toasts');
    const ICONS = { ok: 'check', error: 'alert', info: 'info' };

    function dismiss(node) {
      if (!node.isConnected || node.classList.contains('is-leaving')) return;
      node.classList.add('is-leaving');
      setTimeout(() => node.remove(), 180);
    }

    function show(message, type = 'info') {
      const node = h('div', { class: `toast toast--${type}`, role: type === 'error' ? 'alert' : 'status' },
        icon(ICONS[type], 'toast__icon'),
        h('span', { class: 'toast__text' }, message),
        h('button', { class: 'toast__close', type: 'button', 'aria-label': 'Fechar notificação', onclick: () => dismiss(node) }, icon('x')));
      host.append(node);
      while (host.children.length > 3) host.firstElementChild.remove();
      setTimeout(() => dismiss(node), CONFIG.toastMs);
    }

    return { ok: (m) => show(m, 'ok'), error: (m) => show(m, 'error'), info: (m) => show(m, 'info') };
  })();

  /* ---------- Peças de interface reutilizadas pelas views ---------- */
  function renderSkeleton(list, count = 3) {
    list.setAttribute('aria-busy', 'true');
    list.replaceChildren(...Array.from({ length: count }, () => h('li', { class: 'skeleton', 'aria-hidden': 'true' })));
  }

  function renderItems(list, nodes) {
    nodes.forEach((node, index) => node.style.setProperty('--i', index));
    list.replaceChildren(...nodes);
    list.setAttribute('aria-busy', 'false');
  }

  function renderEmpty(container, { iconName, title, text }) {
    container.replaceChildren(
      h('span', { class: 'empty__icon' }, icon(iconName)),
      h('h3', { class: 'empty__title' }, title),
      h('p', { class: 'empty__text' }, text));
    container.hidden = false;
  }

  const bloodChip = (type, small = false) =>
    h('span', { class: `blood${small ? ' blood--sm' : ''}`, role: 'img', 'aria-label': `Tipo sanguíneo ${type}` }, h('span', { 'aria-hidden': 'true' }, type));

  const statusPill = (node, status) => {
    const info = STATUS[status] ?? { label: status, pill: '' };
    node.className = `pill ${info.pill}`.trim();
    node.textContent = info.label;
  };

  const keyValue = (pairs) => pairs.flatMap(([term, value]) => [h('dt', {}, term), h('dd', {}, value)]);

  /* ======================= 7. VIEWS ======================= */

  /* ---------- 7.1 Doador (RF01, RF02, RF05) ---------- */
  const donorView = (() => {
    const state = { donor: null };
    let ui;

    function mapUi() {
      ui = {
        guest: $('#d-guest'), session: $('#d-session'), welcome: $('#d-welcome'), welcomeId: $('#d-welcome-id'),
        avatar: $('#d-avatar'), name: $('#d-name'), meta: $('#d-meta'), blood: $('#d-blood'),
        alerts: $('#d-alerts'), empty: $('#d-empty'), elig: $('#d-elig'), ficha: $('#d-ficha'),
        dialogEdit: $('#d-dialog-edit'), dialogDonation: $('#d-dialog-donation'),
      };
    }

    async function signIn(id, { welcome = false } = {}) {
      state.donor = await api.donor.get(id);
      storage.set('doadorId', String(state.donor.id));
      render();
      ui.welcome.hidden = !welcome;
      ui.welcomeId.textContent = welcome ? `#${state.donor.id}` : '';
      await loadAlerts();
    }

    function signOut() {
      state.donor = null;
      storage.remove('doadorId');
      render();
      notify.info('Você saiu da sua conta.');
    }

    function render() {
      const donor = state.donor;
      ui.guest.hidden = Boolean(donor);
      ui.session.hidden = !donor;
      if (!donor) return;
      ui.avatar.textContent = initialOf(donor.nome);
      ui.name.textContent = donor.nome;
      ui.meta.textContent = `ID #${donor.id} · ${donor.cidade}`;
      ui.blood.replaceChildren(h('span', {}, donor.tipoSanguineo));
      ui.blood.setAttribute('role', 'img');
      ui.blood.setAttribute('aria-label', `Tipo sanguíneo ${donor.tipoSanguineo}`);
      const age = ageFrom(donor.dataNascimento);
      ui.ficha.replaceChildren(...keyValue([
        ['Nascimento', formatDate(donor.dataNascimento)],
        ['Idade', age === null ? '—' : plural(age, 'ano', 'anos')],
        ['Cidade', donor.cidade],
        ['Tipo sanguíneo', donor.tipoSanguineo],
        ['Última doação', donor.ultimaDoacao ? formatDate(donor.ultimaDoacao) : 'Não registrada'],
      ]));
      renderEligibility(donor);
    }

    /** Mostra se o doador está apto e, no intervalo, quanto falta (barra de progresso). */
    function renderEligibility(donor) {
      let pillClass = 'pill--ok';
      let pillText = 'Apto a doar';
      let text = 'Nenhuma doação registrada. Ao doar, registre a data para acompanharmos o seu intervalo.';
      let percent = null;

      if (donor.ultimaDoacao) {
        const last = parseISODate(donor.ultimaDoacao);
        const next = parseISODate(donor.proximaDataPermitida);
        const total = Math.max(daysBetween(last, next), 1);
        const elapsed = clamp(daysBetween(last, parseISODate(todayISO())), 0, total);
        percent = donor.podeDoarHoje ? 100 : Math.round((elapsed / total) * 100);
        if (donor.podeDoarHoje) {
          text = `Intervalo de ${total} dias cumprido. Sua última doação foi em ${formatDate(donor.ultimaDoacao)}.`;
        } else {
          const remaining = total - elapsed;
          pillClass = 'pill--warn';
          pillText = 'Em intervalo';
          text = `Você poderá doar novamente em ${formatDate(donor.proximaDataPermitida)}${remaining > 0 ? ` (${plural(remaining, 'dia', 'dias')})` : ''}.`;
        }
      }

      const bar = h('div', { class: `meter__bar${donor.podeDoarHoje ? ' meter__bar--done' : ''}` });
      ui.elig.replaceChildren(
        h('div', { class: 'eligibility__head' }, h('h2', { class: 'card__title' }, 'Elegibilidade'), h('span', { class: `pill ${pillClass}` }, pillText)),
        h('p', { class: 'eligibility__text' }, text),
        percent !== null && h('div', {
          class: 'meter', role: 'progressbar', 'aria-label': 'Progresso do intervalo entre doações',
          'aria-valuemin': '0', 'aria-valuemax': '100', 'aria-valuenow': String(percent),
        }, bar));
      if (percent !== null) nextFrame(() => { bar.style.width = `${percent}%`; });
    }

    function alertItem(alert) {
      const action = isHttps(alert.link)
        ? h('a', { class: 'btn btn--primary btn--sm', href: alert.link, target: '_blank', rel: 'noopener noreferrer' },
          'Agendar', icon('external'), h('span', { class: 'visually-hidden' }, ' (abre em nova aba)'))
        : h('span', { class: 'muted' }, 'Link indisponível');
      return h('li', { class: 'item item--alert' },
        bloodChip(alert.tipo, true),
        h('div', {},
          h('h3', { class: 'item__title' }, alert.instituicao),
          h('p', { class: 'item__meta' },
            h('span', {}, icon('pin'), alert.local),
            h('span', {}, icon('calendar'), `Publicado em ${formatDate(alert.publicadoEm)}`))),
        h('div', { class: 'item__action' }, action));
    }

    async function loadAlerts({ silent = false } = {}) {
      if (!state.donor) return;
      if (!silent || !ui.alerts.children.length) renderSkeleton(ui.alerts);
      ui.empty.hidden = true;
      try {
        const alerts = await api.donor.alerts(state.donor.id);
        renderItems(ui.alerts, alerts.map(alertItem));
        if (!alerts.length) {
          const inInterval = !state.donor.podeDoarHoje;
          renderEmpty(ui.empty, inInterval
            ? { iconName: 'clock', title: 'Você está no intervalo entre doações', text: `Os alertas voltam a aparecer a partir de ${formatDate(state.donor.proximaDataPermitida)}.` }
            : { iconName: 'bell', title: 'Nenhum alerta compatível agora', text: `Mostramos apenas alertas do tipo ${state.donor.tipoSanguineo} em ${state.donor.cidade}. Volte mais tarde ou toque em Atualizar.` });
        }
      } catch (error) {
        ui.alerts.replaceChildren();
        ui.alerts.setAttribute('aria-busy', 'false');
        renderEmpty(ui.empty, { iconName: 'alert', title: 'Não foi possível carregar os alertas', text: error.message });
      }
    }

    async function copyId() {
      try {
        await navigator.clipboard.writeText(String(state.donor.id));
        notify.ok('ID copiado.');
      } catch {
        notify.info(`Seu ID é ${state.donor.id}. Anote-o.`);
      }
    }

    function init() {
      mapUi();
      bindAuthSwitch(ui.guest);

      forms.bind($('#d-form-login'), async (data, form) => {
        await signIn(Number(data.get('id')));
        forms.reset(form);
      });

      forms.bind($('#d-form-register'), async (data, form) => {
        const created = await api.donor.create({
          nome: data.get('nome'),
          dataNascimento: data.get('dataNascimento'),
          cidade: data.get('cidade'),
          tipoSanguineo: data.get('tipoSanguineo'),
        });
        forms.reset(form);
        await signIn(created.id, { welcome: true });
        notify.ok('Cadastro concluído.');
      });

      forms.bind($('#d-form-edit'), async (data) => {
        state.donor = await api.donor.update(state.donor.id, {
          nome: data.get('nome'), cidade: data.get('cidade'), tipoSanguineo: data.get('tipoSanguineo'),
        });
        render();
        dialogs.close(ui.dialogEdit);
        notify.ok('Ficha atualizada.');
        await loadAlerts({ silent: true }); // cidade ou tipo podem ter mudado
      });

      forms.bind($('#d-form-donation'), async (data) => {
        state.donor = await api.donor.registerDonation(state.donor.id, data.get('data'));
        render();
        dialogs.close(ui.dialogDonation);
        notify.ok('Doação registrada. Obrigado por salvar vidas!');
        await loadAlerts({ silent: true });
      });

      $('#d-open-edit').addEventListener('click', () => {
        $('#d-edit-nome').value = state.donor.nome;
        $('#d-edit-cidade').value = state.donor.cidade;
        $('#d-edit-tipo').value = state.donor.tipoSanguineo;
        dialogs.open(ui.dialogEdit);
      });
      $('#d-open-donation').addEventListener('click', () => dialogs.open(ui.dialogDonation));
      $('#d-logout').addEventListener('click', signOut);
      $('#d-copy-id').addEventListener('click', copyId);
      forms.bindButton($('#d-refresh'), async () => {
        state.donor = await api.donor.get(state.donor.id);
        render();
        await loadAlerts();
        notify.info('Alertas atualizados.');
      });

      const saved = storage.get('doadorId');
      if (saved) signIn(Number(saved)).catch(() => storage.remove('doadorId'));
    }

    return { init, enter: () => (state.donor ? loadAlerts({ silent: true }) : undefined) };
  })();

  /* ---------- 7.2 Instituição (RF03, RF04) ---------- */
  const institutionView = (() => {
    const state = { institution: null };
    let ui;

    const NOTICES = {
      APROVADA: { cls: 'callout callout--success', icon: 'check', text: 'Cadastro aprovado. Você já pode publicar alertas de sangue.' },
      PENDENTE: { cls: 'callout callout--warn', icon: 'clock', text: 'Cadastro em análise. Quando o Administrador aprovar, a publicação de alertas será liberada. Use "Atualizar status" para conferir.' },
      REJEITADA: { cls: 'callout callout--danger', icon: 'alert', text: 'Cadastro rejeitado pelo Administrador. Não é possível publicar alertas com este cadastro.' },
    };

    function mapUi() {
      ui = {
        guest: $('#i-guest'), session: $('#i-session'), avatar: $('#i-avatar'), name: $('#i-name'), meta: $('#i-meta'),
        status: $('#i-status'), ficha: $('#i-ficha'), notice: $('#i-notice'), alerts: $('#i-alerts'), empty: $('#i-empty'),
        publish: $('#i-open-alert'), dialogAlert: $('#i-dialog-alert'),
      };
    }

    async function signIn(cnpj) {
      state.institution = await api.institution.findByCnpj(cnpj);
      storage.set('cnpj', state.institution.cnpj);
      render();
      await loadAlerts();
    }

    function signOut() {
      state.institution = null;
      storage.remove('cnpj');
      render();
      notify.info('Você saiu da sua conta.');
    }

    function render() {
      const inst = state.institution;
      ui.guest.hidden = Boolean(inst);
      ui.session.hidden = !inst;
      if (!inst) return;
      ui.avatar.textContent = initialOf(inst.nome);
      ui.name.textContent = inst.nome;
      ui.meta.textContent = `${inst.tipo} · ${inst.cidade}`;
      statusPill(ui.status, inst.status);
      ui.ficha.replaceChildren(...keyValue([['CNPJ', inst.cnpj], ['Cidade', inst.cidade], ['Canal oficial', inst.canalOficial]]));
      const notice = NOTICES[inst.status] ?? NOTICES.PENDENTE;
      ui.notice.className = notice.cls;
      ui.notice.replaceChildren(icon(notice.icon, 'callout__icon'), h('p', {}, notice.text));
      ui.publish.disabled = inst.status !== 'APROVADA';
    }

    function alertItem(alert) {
      return h('li', { class: 'item item--alert' },
        bloodChip(alert.tipo, true),
        h('div', {},
          h('h3', { class: 'item__title' }, alert.local),
          h('p', { class: 'item__meta' }, h('span', {}, icon('calendar'), `Publicado em ${formatDate(alert.publicadoEm)}`))),
        isHttps(alert.link)
          ? h('div', { class: 'item__action' }, h('a', { class: 'btn btn--secondary btn--sm', href: alert.link, target: '_blank', rel: 'noopener noreferrer' }, 'Ver link', icon('external'), h('span', { class: 'visually-hidden' }, ' (abre em nova aba)')))
          : null);
    }

    async function loadAlerts({ silent = false } = {}) {
      if (!state.institution) return;
      if (!silent || !ui.alerts.children.length) renderSkeleton(ui.alerts, 2);
      ui.empty.hidden = true;
      try {
        const alerts = await api.institution.alerts(state.institution.id);
        renderItems(ui.alerts, alerts.map(alertItem));
        if (!alerts.length) {
          renderEmpty(ui.empty, { iconName: 'bell', title: 'Nenhum alerta publicado', text: 'Quando a instituição estiver aprovada, publique alertas para chegar aos doadores compatíveis.' });
        }
      } catch (error) {
        ui.alerts.replaceChildren();
        ui.alerts.setAttribute('aria-busy', 'false');
        renderEmpty(ui.empty, { iconName: 'alert', title: 'Não foi possível carregar os alertas', text: error.message });
      }
    }

    async function refreshStatus() {
      state.institution = await api.institution.get(state.institution.id);
      render();
      await loadAlerts({ silent: true });
    }

    function init() {
      mapUi();
      bindAuthSwitch(ui.guest);

      forms.bind($('#i-form-login'), async (data, form) => {
        await signIn(data.get('cnpj'));
        forms.reset(form);
      });

      forms.bind($('#i-form-register'), async (data, form) => {
        const created = await api.institution.create({
          nome: data.get('nome'), cnpj: data.get('cnpj'), tipo: data.get('tipo'),
          cidade: data.get('cidade'), canalOficial: data.get('canalOficial'),
        });
        forms.reset(form);
        await signIn(created.cnpj);
        notify.ok('Cadastro enviado. Aguarde a aprovação do Administrador.');
      });

      forms.bind($('#i-form-alert'), async (data) => {
        await api.institution.publish(state.institution.id, {
          cidade: data.get('cidade'), local: data.get('local'), tipoSanguineo: data.get('tipoSanguineo'), link: data.get('link'),
        });
        dialogs.close(ui.dialogAlert);
        notify.ok('Alerta publicado.');
        await loadAlerts({ silent: true });
      });

      ui.publish.addEventListener('click', () => {
        dialogs.open(ui.dialogAlert);
        // Como no terminal, a campanha tem cidade própria; sugerimos a cidade da instituição.
        $('#i-alert-cidade').value = state.institution.cidade;
        $('#i-alert-local').focus();
      });
      $('#i-logout').addEventListener('click', signOut);
      forms.bindButton($('#i-refresh-status'), async () => {
        await refreshStatus();
        notify.info(`Status atual: ${STATUS[state.institution.status]?.label ?? state.institution.status}.`);
      });

      const saved = storage.get('cnpj');
      if (saved) signIn(saved).catch(() => storage.remove('cnpj'));
    }

    return { init, enter: () => (state.institution ? refreshStatus() : undefined) };
  })();

  /* ---------- 7.3 Administrador (RF03) ---------- */
  const adminView = (() => {
    const state = { institutions: [], rejecting: null, unlocked: false };
    let ui;

    const currentFilter = () => $('input[name="a-filter"]:checked')?.value ?? 'PENDENTE';
    const countBy = (status) => state.institutions.filter((i) => i.status === status).length;

    function mapUi() {
      ui = {
        guest: $('#a-guest'), session: $('#a-session'), senha: $('#a-senha'), toggle: $('#a-senha-toggle'),
        list: $('#a-list'), empty: $('#a-empty'), dialogReject: $('#a-dialog-reject'), rejectName: $('#a-reject-name'),
        counts: { PENDENTE: $('#a-count-pend'), APROVADA: $('#a-count-ok'), REJEITADA: $('#a-count-rej') },
      };
    }

    /** Mostra a tela de senha ou o painel, conforme o acesso foi liberado. */
    function renderGate() {
      ui.guest.hidden = state.unlocked;
      ui.session.hidden = !state.unlocked;
    }

    function setPasswordVisible(visible) {
      ui.senha.type = visible ? 'text' : 'password';
      ui.toggle.setAttribute('aria-pressed', String(visible));
      ui.toggle.setAttribute('aria-label', visible ? 'Ocultar senha' : 'Mostrar senha');
      $('use', ui.toggle).setAttribute('href', visible ? '#icon-eye-off' : '#icon-eye');
    }

    async function unlock(senha) {
      let hash;
      try {
        hash = await sha256Hex(senha);
      } catch (error) {
        error.local = true;
        throw error;
      }
      if (hash !== CONFIG.adminSenhaSha256) {
        // Mesmo texto do terminal: "Senha incorreta."
        const error = new Error('Senha incorreta.');
        error.local = true;
        ui.guest.classList.remove('is-shaking');
        nextFrame(() => ui.guest.classList.add('is-shaking'));
        throw error;
      }
      state.unlocked = true;
      storage.set('admin', '1'); // vale só para esta aba (sessionStorage)
      renderGate();
      notify.ok('Acesso de administrador liberado.');
      await load();
    }

    function lock() {
      state.unlocked = false;
      state.institutions = [];
      storage.remove('admin');
      ui.list.replaceChildren();
      renderGate();
      notify.info('Você saiu da área do administrador.');
    }

    function renderStats() {
      for (const [status, node] of Object.entries(ui.counts)) node.textContent = String(countBy(status));
    }

    function institutionItem(inst) {
      const actions = inst.status === 'PENDENTE'
        ? h('div', { class: 'item__actions' },
          forms.bindButton(h('button', { class: 'btn btn--success btn--sm', type: 'button' }, icon('check'), 'Aprovar'), () => decide(inst, 'approve')),
          h('button', { class: 'btn btn--danger btn--sm', type: 'button', onclick: () => askReject(inst) }, icon('x'), 'Rejeitar'))
        : null;
      const statusNode = h('span', { class: 'pill' });
      statusPill(statusNode, inst.status);
      return h('li', { class: 'item' },
        h('span', { class: 'avatar avatar--square', 'aria-hidden': 'true' }, initialOf(inst.nome)),
        h('div', {},
          h('h3', { class: 'item__title' }, inst.nome),
          h('p', { class: 'item__meta' }, h('span', {}, icon('pin'), `${inst.tipo} · ${inst.cidade}`))),
        h('dl', { class: 'kv item__details' }, ...keyValue([['CNPJ', inst.cnpj], ['Canal oficial', inst.canalOficial]]), h('dt', {}, 'Status'), h('dd', {}, statusNode)),
        actions);
    }

    function renderList() {
      const onlyPending = currentFilter() === 'PENDENTE';
      const visible = onlyPending ? state.institutions.filter((i) => i.status === 'PENDENTE') : state.institutions;
      renderItems(ui.list, visible.map(institutionItem));
      ui.empty.hidden = visible.length > 0;
      if (!visible.length) {
        renderEmpty(ui.empty, onlyPending
          ? { iconName: 'check', title: 'Tudo em dia', text: 'Não há cadastros aguardando aprovação.' }
          : { iconName: 'building', title: 'Nenhuma instituição cadastrada', text: 'Os cadastros enviados pelas instituições aparecerão aqui.' });
      }
    }

    async function load({ silent = false } = {}) {
      if (!silent || !ui.list.children.length) renderSkeleton(ui.list);
      ui.empty.hidden = true;
      try {
        state.institutions = await api.admin.list(true);
        renderStats();
        renderList();
      } catch (error) {
        ui.list.replaceChildren();
        ui.list.setAttribute('aria-busy', 'false');
        renderEmpty(ui.empty, { iconName: 'alert', title: 'Não foi possível carregar as instituições', text: error.message });
      }
    }

    async function decide(inst, action) {
      await api.admin[action](inst.id);
      notify.ok(`Cadastro de ${inst.nome} ${action === 'approve' ? 'aprovado' : 'rejeitado'}.`);
      await load({ silent: true });
    }

    function askReject(inst) {
      state.rejecting = inst;
      ui.rejectName.textContent = inst.nome;
      dialogs.open(ui.dialogReject);
    }

    function init() {
      mapUi();
      state.unlocked = storage.get('admin') === '1';
      renderGate();

      forms.bind($('#a-form-login'), async (data, form) => {
        await unlock(data.get('senha'));
        forms.reset(form);
        setPasswordVisible(false);
      });
      ui.toggle.addEventListener('click', () => setPasswordVisible(ui.senha.type === 'password'));
      ui.guest.addEventListener('animationend', () => ui.guest.classList.remove('is-shaking'));
      $('#a-logout').addEventListener('click', lock);

      $$('input[name="a-filter"]').forEach((radio) => radio.addEventListener('change', renderList));
      forms.bindButton($('#a-refresh'), () => load());
      forms.bind($('#a-form-reject'), async () => {
        await decide(state.rejecting, 'reject');
        dialogs.close(ui.dialogReject);
      });
    }

    return { init, enter: () => (state.unlocked ? load({ silent: true }) : undefined) };
  })();

  /* ---------- 7.4 Requisitos para doar (RF06) ---------- */
  const rulesView = (() => {
    let loaded = false;

    async function enter() {
      if (loaded) return;
      const error = $('#r-error');
      error.hidden = true;
      try {
        const rules = await api.rules();
        const fill = (selector, items) => $(selector).replaceChildren(...items.map((text) => h('li', {}, text)));
        fill('#r-req', rules.requisitosBasicos);
        fill('#r-imp', rules.impedimentosTemporarios);
        fill('#r-int', rules.intervalos);
        loaded = true;
      } catch (e) {
        error.textContent = e.message;
        error.hidden = false;
      }
    }

    return { init() {}, enter };
  })();

  const views = { doador: donorView, instituicao: institutionView, admin: adminView, regras: rulesView };

  /* ======================= 8. TEMA, ROTEADOR E INICIALIZAÇÃO ======================= */
  const theme = (() => {
    const root = document.documentElement;
    const button = $('#theme-toggle');
    const media = window.matchMedia ? window.matchMedia('(prefers-color-scheme: dark)') : { matches: false, addEventListener() {} };
    const isDark = () => root.dataset.theme === 'dark' || (root.dataset.theme !== 'light' && media.matches);

    function paint() {
      const dark = isDark();
      button.setAttribute('aria-pressed', String(dark));
      $('use', button).setAttribute('href', dark ? '#icon-sun' : '#icon-moon');
    }

    function init() {
      const saved = storage.get('theme', 'local');
      if (saved === 'light' || saved === 'dark') root.dataset.theme = saved;
      button.addEventListener('click', () => {
        root.dataset.theme = isDark() ? 'light' : 'dark';
        storage.set('theme', root.dataset.theme, 'local');
        paint();
      });
      media.addEventListener?.('change', paint);
      paint();
    }

    return { init };
  })();

  /** Roteador por hash (#/doador): permite favoritos, botão voltar e links diretos. */
  const router = (() => {
    let firstRender = true;
    const current = () => {
      const match = location.hash.match(/^#\/(\w+)/);
      return match && match[1] in ROUTES ? match[1] : 'inicio';
    };

    function render() {
      const route = current();
      $$('.view').forEach((view) => { view.hidden = view.dataset.view !== route; });
      $$('.nav__link').forEach((link) => {
        if (link.dataset.route === route) link.setAttribute('aria-current', 'page');
        else link.removeAttribute('aria-current');
      });
      document.title = route === 'inicio' ? 'Alerta Vida · Alertas de doação de sangue compatíveis com você' : `${ROUTES[route]} · Alerta Vida`;
      window.scrollTo({ top: 0 });
      if (!firstRender) $('h1', $(`.view[data-view="${route}"]`))?.focus({ preventScroll: true });
      firstRender = false;
      Promise.resolve(views[route]?.enter()).catch((error) => console.error(error));
    }

    return { init() { window.addEventListener('hashchange', render); render(); } };
  })();

  function init() {
    // Selects de tipo sanguíneo são preenchidos a partir de uma única lista.
    for (const select of $$('select[data-blood-select]')) {
      const options = CONFIG.bloodTypes.map((type) => h('option', { value: type }, type));
      select.append(...options);
    }
    // Limites de data: nascimento e doação nunca no futuro.
    $('#d-donation-date').max = todayISO();
    // Nascimento: entre 16 e 69 anos completos, igual à validação do Main.java.
    $('#d-nasc').max = shiftISO(todayISO(), { years: -CONFIG.idadeMinima });
    $('#d-nasc').min = shiftISO(todayISO(), { years: -(CONFIG.idadeMaxima + 1), days: 1 });

    document.addEventListener('input', (event) => {
      if (event.target.matches?.('[data-mask="cnpj"]')) event.target.value = maskCnpj(event.target.value);
    });

    theme.init();
    Object.values(views).forEach((view) => view.init());
    router.init();
  }

  window.addEventListener('unhandledrejection', (event) => {
    console.error(event.reason);
    notify.error('Algo deu errado. Tente novamente.');
  });

  init();
})();
