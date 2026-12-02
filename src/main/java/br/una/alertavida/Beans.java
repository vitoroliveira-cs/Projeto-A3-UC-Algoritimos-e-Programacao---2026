package br.una.alertavida;

import br.una.alertavida.model.Administrador;
import br.una.alertavida.repository.AlertaRepository;
import br.una.alertavida.repository.DoadorRepository;
import br.una.alertavida.repository.InstituicaoRepository;
import br.una.alertavida.service.AlertaService;
import br.una.alertavida.service.DoadorService;
import br.una.alertavida.service.InstituicaoService;
import br.una.alertavida.service.MotorCompatibilidade;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/** Cria os objetos do domínio uma única vez (singletons) e os entrega ao Spring. */
@Configuration
public class Beans {
    @Bean Clock clock() { return Clock.systemDefaultZone(); }

    @Bean InstituicaoService instituicaoService() {
        return new InstituicaoService(new InstituicaoRepository());
    }

    @Bean DoadorService doadorService(Clock clock) {
        return new DoadorService(new DoadorRepository(), clock);
    }

    @Bean MotorCompatibilidade motor(Clock clock) { return new MotorCompatibilidade(clock); }

    @Bean AlertaService alertaService(InstituicaoService instituicoes, MotorCompatibilidade motor, Clock clock) {
        return new AlertaService(new AlertaRepository(), instituicoes, motor, clock);
    }

    @Bean Administrador administrador() { return new Administrador("Administrador"); }
}