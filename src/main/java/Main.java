// eu dei uma estudada esse fds e vou deixar uma breve explicação de cada coisa que a gente "não viu" ainda

import java.util.Scanner;

//em resumo ele vai entender e armazenar as datas
//vai ser útil pra gente armazenar dtt de nascimento, ultima doação, etc
import java.time.LocalDate;

//pra ser honesto, não entendi direito a diferença desses 2, vou pedir uma explicação melhor pro Jardel
//mas em resumo, calcula a diferença de datas
//vai ser útil pra ver se a pessoa pode doar ou não devido a última doação
import java.time.Period;
import java.time.temporal.ChronoUnit;

//e esses dois é mais pra decorar mesmo, eles respectivamente:
//define o formato da data (exemplo: 22/04/2008)
//identifica quando foi digitado em um formato errado
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

// ---- usados so no MODO WEB (servidor HTML), ver o final do arquivo ----
//o servidor ja vem dentro do proprio Java (nao precisa instalar nada)
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.HashMap;

public class Main {

    // CONFIGURACOES
    //Se a gente usasse POO isso aqui tudo (p.s:até as coisas de baixo) teriam que ser private
    //esse final aí, em resumo: Depois que definimos um valor a elas, isso NÃO pode ser alterado
    //por isso, o intervalo já tá definido em 90 (90 dias !)
    static final Scanner sc = new Scanner(System.in);
    static final int INTERVALO_MINIMO_DIAS = 90;
    static final String SENHA_ADMIN = "admin123";

    //Vo separar esse aqui pra explicar:
    //basicamente isso aqui vai definir o formato que a gente quer da data, no caso vai ser dia/mês/ano
    //como eu disse, é mais pra decorar e organizar mesmo
    //vim do futuro pra desabafar, essa ##### tem que ser em ingles mesmo, o ano tem que ser yyyy se não da erro e te deixa maluco.
    static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // USUARIOS
    // Aqui é praticamente a mesma coisa do codigo anterior, mas agora a gente usa o LocalDate e
    //acrescentei algumas coisas também, na realidade, a maioria eu juntei aqui pra cima
    static int[] idsDoadores = new int[999];
    static String[] nomes = new String[999];
    static LocalDate[] nascimentos = new LocalDate[999];
    static String[] cidades = new String[999];
    static String[] tiposSanguineos = new String[999];
    static LocalDate[] ultimasDoacoes = new LocalDate[999];
    static int totalDoadores = 0;

    // EMPRESAS
    // Acrescentei algumas coisas E agora eles vão ser lidos ! Finalmente
    static int[] idsInstituicoes = new int[999];
    static String[] nomesInstituicoes = new String[999];
    static String[] cnpjs = new String[999];
    static String[] tiposInstituicoes = new String[999];
    static String[] cidadesInstituicoes = new String[999];
    static String[] canaisOficiais = new String[999];
    static String[] statusInstituicoes = new String[999];
    static int totalInstituicoes = 0;

    // ALERTAS
    // como o Vitor pediu, fiz uma parte para os Alertas também
    static int[] idsAlertas = new int[999];
    static int[] idsInstituicoesAlertas = new int[999];
    static String[] cidadesAlertas = new String[999];
    static String[] locaisAlertas = new String[999];
    static String[] tiposSolicitados = new String[999];
    static String[] linksAlertas = new String[999];
    static LocalDate[] datasPublicacao = new LocalDate[999];
    static int totalAlertas = 0;

    //Tá acima de onde a gente geralmente começa, apenas pra organizar melhor

    public static void main(String[] args) {

        // CADASTROS DE EXEMPLO
        // Jardel tinha solicitado pra ficar mais fácil pra quando formos testar, quebrei a cabeça no localDate mas deu bom kkkkkkkkk
        // esse null em ultimas doações significa que não doou ainda, aí o valor está como se fosse 0 (vazio)


        // USUARIOS EXEMPLOS
        nomes[0] = "Lucas Almeida";
        idsDoadores[0] = 1;
        nascimentos[0] = LocalDate.of(2000, 5, 12);
        cidades[0] = "Sete Lagoas";
        tiposSanguineos[0] = "O+";
        ultimasDoacoes[0] = null;

        nomes[1] = "Mariana Costa";
        idsDoadores[1] = 2;
        nascimentos[1] = LocalDate.of(1998, 8, 21);
        cidades[1] = "Sete Lagoas";
        tiposSanguineos[1] = "A+";
        ultimasDoacoes[1] = null;

        nomes[2] = "Rafael Souza";
        idsDoadores[2] = 3;
        nascimentos[2] = LocalDate.of(2002, 3, 9);
        cidades[2] = "Belo Horizonte";
        tiposSanguineos[2] = "B-";
        ultimasDoacoes[2] = null;

        totalDoadores = 3;


        //EMPRESAS EXEMPLO

        nomesInstituicoes[0] = "Hemocentro Vida";
        idsInstituicoes[0] = 1;
        cnpjs[0] = "12345678000199";
        tiposInstituicoes[0] = "Hemocentro";
        cidadesInstituicoes[0] = "Sete Lagoas";
        canaisOficiais[0] = "https://www.exemplo.com.br";
        statusInstituicoes[0] = "APROVADA";

        nomesInstituicoes[1] = "Hospital Sao Lucas";
        idsInstituicoes[1] = 2;
        cnpjs[1] = "23456789000188";
        tiposInstituicoes[1] = "Hospital com hemoterapia";
        cidadesInstituicoes[1] = "Sete Lagoas";
        canaisOficiais[1] = "https://www.exemplo2.com.br";
        statusInstituicoes[1] = "APROVADA";

        nomesInstituicoes[2] = "Hemocentro Esperanca";
        idsInstituicoes[2] = 3;
        cnpjs[2] = "34567890000177";
        tiposInstituicoes[2] = "Hemocentro";
        cidadesInstituicoes[2] = "Belo Horizonte";
        canaisOficiais[2] = "https://www.exemplo3.com.br";
        statusInstituicoes[2] = "APROVADA";

        totalInstituicoes = 3;

        // ALERTAS EXEMPLO

        idsAlertas[0] = 1;
        idsInstituicoesAlertas[0] = 1;
        cidadesAlertas[0] = "Sete Lagoas";
        locaisAlertas[0] = "Faculdade Una Sete Lagoas,";
        tiposSolicitados[0] = "O+";
        linksAlertas[0] = "https://www.exemplo.com.br/campanha";
        datasPublicacao[0] = LocalDate.now() ;

        idsAlertas[1] = 2;
        idsInstituicoesAlertas[1] = 2;
        cidadesAlertas[1] = "Sete Lagoas";
        locaisAlertas[1] = "Avenida Norte Sul, Centro";
        tiposSolicitados[1] = "A+";
        linksAlertas[1] = "https://www.exemplo2.com.br/campanha";
        datasPublicacao[1] = LocalDate.now()  ;

        idsAlertas[2] = 3;
        idsInstituicoesAlertas[2] = 3;
        cidadesAlertas[2] = "Belo Horizonte";
        locaisAlertas[2] = "Rua da Saúde, Savassi";
        tiposSolicitados[2] = "B-";
        linksAlertas[2] = "https://www.exemplo3.com.br/campanha";
        datasPublicacao[2] = LocalDate.now()  ;

        totalAlertas = 3;

        // ESCOLHA DO MODO
        // Terminal = o programa de sempre (menus). Site = abre um servidor local e o HTML usa esses mesmos arrays.
        // Dica: quem passar --web como argumento pula essa pergunta.
        boolean modoWeb = false;

        for (String arg : args) {
            if (arg.equals("--web")) {
                modoWeb = true;
            }
        }

        if (!modoWeb) {
            System.out.println("Como deseja iniciar?");
            System.out.println("1 - Terminal (menus)");
            System.out.println("2 - Site (HTML no navegador)");
            System.out.print("Escolha: ");
            modoWeb = sc.nextLine().trim().equals("2");
        }

        if (modoWeb) {
            iniciarServidorWeb(args);
            return; // o servidor continua rodando sozinho; o menu do terminal nao é usado
        }

        //Aqui começa:

        int opcao = -1;

        do {
            System.out.println("\n=================================");
            System.out.println("           ALERTA VIDA             ");
            System.out.println("=================================");
            System.out.println("1 - Área do Doador");
            System.out.println("2 - Área da Instituição");
            System.out.println("3 - Área do Administrador");
            System.out.println("4 - Regras para doação de sangue");
            System.out.println("0 - Sair");
            System.out.print("Escolha uma opção: ");

            opcao = sc.nextInt();
            sc.nextLine();

            //novamente, uso o sc.nextLine() aqui pra não bugar com o próximo, por algum motivo o espaço do
            //enter vai pro próximo

            // AREA DO DOADOR
            if (opcao == 1) {

                int opcaoDoador = -1;

                do {
                    System.out.println("\n========== ÁREA DO DOADOR ==========");
                    System.out.println("1 - Cadastrar novo doador");
                    System.out.println("2 - Acessar ficha do doador");
                    System.out.println("3 - Atualizar dados do doador");
                    System.out.println("4 - Registrar última doação");
                    System.out.println("5 - Consultar alertas compatíveis");
                    System.out.println("0 - Voltar");
                    System.out.print("Escolha: ");

                    opcaoDoador = sc.nextInt();
                    sc.nextLine();

                    // CADASTRAR DOADOR
                    if (opcaoDoador == 1) {

                        System.out.println("\n--- CADASTRO DE DOADOR ---");

                        System.out.print("Nome completo: ");
                        nomes[totalDoadores] = sc.nextLine();

                        System.out.print("Data de nascimento (DD/MM/AAAA): ");

                        //aqui vem um comando "novo", basicamente, pelo que eu entendi, nem sempre o localData funfa
                        //porque se a pessoa digitar a data no formato errado, vai dar erro e crashar
                        //então por isso que usamos o try que vai pegar a proxima linha, e tentar compilar
                        //se der errado, ele vai falar que a data tá invalida

                        while (true) {
                            try {
                                nascimentos[totalDoadores] =
                                        LocalDate.parse(sc.nextLine(), FORMATO_DATA);

                                break; // data válida: sai do while e continua o cadastro

                            } catch (DateTimeParseException e) {
                                System.out.println("Data inválida. Use DD/MM/AAAA.");
                                System.out.print("Digite a data novamente (Dia/Mês/Ano): ");
                            }
                        }

                            System.out.print("Cidade: ");
                            cidades[totalDoadores] = sc.nextLine();
                            System.out.println("Tipo sanguíneo:");
                            System.out.println("1 - A+   2 - A-   3 - B+   4 - B-");
                            System.out.println("5 - AB+  6 - AB-  7 - O+   8 - O-");
                            System.out.print("Escolha: ");

                            int tipo = sc.nextInt();
                            sc.nextLine();

                            if (tipo == 1) tiposSanguineos[totalDoadores] = "A+";
                            else if (tipo == 2) tiposSanguineos[totalDoadores] = "A-";
                            else if (tipo == 3) tiposSanguineos[totalDoadores] = "B+";
                            else if (tipo == 4) tiposSanguineos[totalDoadores] = "B-";
                            else if (tipo == 5) tiposSanguineos[totalDoadores] = "AB+";
                            else if (tipo == 6) tiposSanguineos[totalDoadores] = "AB-";
                            else if (tipo == 7) tiposSanguineos[totalDoadores] = "O+";
                            else if (tipo == 8) tiposSanguineos[totalDoadores] = "O-";
                            else tiposSanguineos[totalDoadores] = "O+";

                            idsDoadores[totalDoadores] = totalDoadores + 1;
                            ultimasDoacoes[totalDoadores] = null;

                            System.out.println("Doador cadastrado! ID: " +
                                    idsDoadores[totalDoadores]);

                            totalDoadores++;

                    }


                    // ACESSAR FICHA
                    else if (opcaoDoador == 2) {

                        System.out.print("Digite o ID do doador: ");
                        int idBusca = sc.nextInt();
                        sc.nextLine();

//Isso aqui vai buscar o ID do doador, como no array começa no 0, precisamos botar -1

                        int posicao = -1;

                        for (int i = 0; i < totalDoadores; i++) {
                            if (idsDoadores[i] == idBusca) {
                                posicao = i;
                            }
                        }



                        if (posicao == -1) {
                            System.out.println("Doador não encontrado.");
                        } else {
                            System.out.println("\n========== FICHA DO DOADOR ==========");
                            System.out.println("ID: " + idsDoadores[posicao]);
                            System.out.println("Nome: " + nomes[posicao]);
                            System.out.println("Nascimento: " +
                                    nascimentos[posicao].format(FORMATO_DATA));
                            System.out.println("Idade: " +
                                    Period.between(nascimentos[posicao],
                                            LocalDate.now()).getYears());
                            System.out.println("Cidade: " + cidades[posicao]);
                            System.out.println("Tipo sanguíneo: " +
                                    tiposSanguineos[posicao]);

                            if (ultimasDoacoes[posicao] == null) {
                                System.out.println("Última doação: Nao registrada");
                            } else {
                                System.out.println("Última doação: " +
                                        ultimasDoacoes[posicao].format(FORMATO_DATA));
                            }
                        }
                    }

                    // ATUALIZAR DADOS
                    else if (opcaoDoador == 3) {

                        System.out.print("Digite o ID do doador: ");
                        int idBusca = sc.nextInt();
                        sc.nextLine();

                        int posicao = -1;

                        for (int i = 0; i < totalDoadores; i++) {
                            if (idsDoadores[i] == idBusca) {
                                posicao = i;
                            }
                        }

                        if (posicao == -1) {
                            System.out.println("Doador não encontrado.");
                        } else {
                            System.out.println("1 - Alterar nome");
                            System.out.println("2 - Alterar cidade");
                            System.out.println("3 - Alterar tipo sanguíneo");
                            System.out.print("Escolha: ");

                            int alteracao = sc.nextInt();
                            sc.nextLine();

                            if (alteracao == 1) {
                                System.out.print("Novo nome: ");
                                nomes[posicao] = sc.nextLine();

                            } else if (alteracao == 2) {
                                System.out.print("Nova cidade: ");
                                cidades[posicao] = sc.nextLine();

                            } else if (alteracao == 3) {
                                System.out.println("1 - A+  2 - A-  3 - B+  4 - B-");
                                System.out.println("5 - AB+ 6 - AB- 7 - O+ 8 - O-");
                                System.out.print("Escolha: ");

                                int tipo = sc.nextInt();
                                sc.nextLine();

                                if (tipo == 1) tiposSanguineos[posicao] = "A+";
                                else if (tipo == 2) tiposSanguineos[posicao] = "A-";
                                else if (tipo == 3) tiposSanguineos[posicao] = "B+";
                                else if (tipo == 4) tiposSanguineos[posicao] = "B-";
                                else if (tipo == 5) tiposSanguineos[posicao] = "AB+";
                                else if (tipo == 6) tiposSanguineos[posicao] = "AB-";
                                else if (tipo == 7) tiposSanguineos[posicao] = "O+";
                                else if (tipo == 8) tiposSanguineos[posicao] = "O-";
                                else System.out.println("Tipo inválido.");
                            } else {
                                System.out.println("Opção inválida.");
                            }

                            System.out.println("Operação finalizada.");
                        }
                    }

                    // REGISTRAR ULTIMA DOACAO
                    else if (opcaoDoador == 4) {

                        System.out.print("Digite o ID do doador: ");
                        int idBusca = sc.nextInt();
                        sc.nextLine();

                        int posicao = -1;

                        for (int i = 0; i < totalDoadores; i++) {
                            if (idsDoadores[i] == idBusca) {
                                posicao = i;
                            }
                        }

                        if (posicao == -1) {
                            System.out.println("Doador não encontrado.");
                        } else {
                            System.out.print("Data da última doação (DD/MM/AAAA): ");

                            try {
                                LocalDate dataDigitada =
                                        LocalDate.parse(sc.nextLine(), FORMATO_DATA);

                                //traduzindo: se a data estiver depois de hoje, invalido
                                if (dataDigitada.isAfter(LocalDate.now())) {
                                    System.out.println("A data não pode estar no futuro.");
                                } else {
                                    ultimasDoacoes[posicao] = dataDigitada;
                                    System.out.println("Data registrada!");
                                }

                            } catch (DateTimeParseException e) {
                                System.out.println("Data inválida. Use DD/MM/AAAA.");
                            }
                        }
                    }

                    // CONSULTAR ALERTAS COMPATIVEIS

                    //isso aqui deu uma dor de cabeça insana. Foi o último que fiz, reajustei aqui para cima como organização
                    // possivelmente terá menos explicação porque posterguei esse aqui mas tá tudo explicadinho durante o código
                    else if (opcaoDoador == 5) {

                        System.out.print("Digite o ID do doador: ");
                        int idBusca = sc.nextInt();
                        sc.nextLine();

                        int posicaoDoador = -1;

                        for (int i = 0; i < totalDoadores; i++) {
                            if (idsDoadores[i] == idBusca) {
                                posicaoDoador = i;
                            }
                        }

                        if (posicaoDoador == -1) {
                            System.out.println("Doador não encontrado.");
                        } else {
                            int encontrou = 0;

                            for (int i = 0; i < totalAlertas; i++) {

                                int posicaoInstituicao = -1;

                                for (int x = 0; x < totalInstituicoes; x++) {
                                    if (idsInstituicoes[x] ==
                                            idsInstituicoesAlertas[i]) {
                                        posicaoInstituicao = x;
                                    }
                                }

                                if (posicaoInstituicao != -1) {

                                    //se o tipo sanguíneo do doador X, for igual ao tipo solicitado no alerta E
                                    //se a cidade do doador X for a mesma (o .equalsIgnoreCase ignora se for SANTOS ou Santos)

                                    if (tiposSanguineos[posicaoDoador].equals(tiposSolicitados[i]) && cidades[posicaoDoador].equalsIgnoreCase(cidadesAlertas[i]) &&
                                            statusInstituicoes[posicaoInstituicao]
                                                    .equals("APROVADA")) {

                                        //esse aqui vai ver a data da ultima doação
                                        //o || = OU . Ou seja, null OU
                                        //e o ChronoUnit.Days.between faz o calculo dos DIAS de hoje até o intervalo minimo de dias (90 já pré programado)

                                        if (ultimasDoacoes[posicaoDoador] == null ||
                                                ChronoUnit.DAYS.between(
                                                        ultimasDoacoes[posicaoDoador],
                                                        LocalDate.now()) >=
                                                        INTERVALO_MINIMO_DIAS) {

                                            encontrou++;

                                            System.out.println("\nAlerta " +
                                                    idsAlertas[i]);
                                            System.out.println("Instituição: " +
                                                    nomesInstituicoes[posicaoInstituicao]);
                                            System.out.println("Cidade: " +
                                                    cidadesAlertas[i]);
                                            System.out.println("Local: " +
                                                    locaisAlertas[i]);
                                            System.out.println("Tipo solicitado: " +
                                                    tiposSolicitados[i]);
                                            System.out.println("Publicado em: " +
                                                    datasPublicacao[i].format(FORMATO_DATA));
                                            System.out.println("Link: " +
                                                    linksAlertas[i]);
                                        }
                                    }
                                }
                            }

                            if (encontrou == 0) {
                                System.out.println("Nenhum alerta compativel encontrado.");
                            }
                        }
                    }

                } while (opcaoDoador != 0);
            }

            // AREA DA INSTITUICAO
            else if (opcao == 2) {

                int opcaoInstituicao = -1;

                do {
                    System.out.println("\n======= ÁREA DA INSTITUIÇÃO =======");
                    System.out.println("1 - Cadastrar instituição");
                    System.out.println("2 - Acessar instituição");
                    System.out.println("0 - Voltar");
                    System.out.print("Escolha: ");

                    opcaoInstituicao = sc.nextInt();
                    sc.nextLine();

                    // CADASTRAR INSTITUICAO
                    if (opcaoInstituicao == 1) {

                        System.out.print("Nome da instituição: ");
                        nomesInstituicoes[totalInstituicoes] = sc.nextLine();

                        System.out.print("CNPJ (14 números, sem pontuação): ");
                        String cnpjDigitado = sc.nextLine();

                        if (cnpjDigitado.length() != 14) {
                            System.out.println("CNPJ deve ter 14 numeros.");
                        } else {
                            cnpjs[totalInstituicoes] = cnpjDigitado;

                            System.out.println("1 - Hemocentro");
                            System.out.println("2 - Hospital com hemoterapia");
                            System.out.print("Escolha o tipo da Instituição: ");

                            int tipoInst = sc.nextInt();
                            sc.nextLine();

                            if (tipoInst == 1) {
                                tiposInstituicoes[totalInstituicoes] = "Hemocentro";
                            } else {
                                tiposInstituicoes[totalInstituicoes] =
                                        "Hospital com hemoterapia";
                            }

                            System.out.print("Cidade: ");
                            cidadesInstituicoes[totalInstituicoes] =
                                    sc.nextLine();

                            System.out.print("Canal oficial: ");
                            canaisOficiais[totalInstituicoes] =
                                    sc.nextLine();

                            idsInstituicoes[totalInstituicoes] =
                                    totalInstituicoes + 1;

                            statusInstituicoes[totalInstituicoes] = "PENDENTE";

                            System.out.println("Instituição cadastrada ! ID: " +
                                    idsInstituicoes[totalInstituicoes]);
                            System.out.println("Aguarde a aprovação do administrador.");

                            totalInstituicoes++;
                        }
                    }

                    // ACESSAR INSTITUICAO
                    else if (opcaoInstituicao == 2) {

                        System.out.print("Digite o CNPJ: ");
                        String cnpjBusca = sc.nextLine();

                        int posicaoInstituicao = -1;

                        //aqui é um pouco confuso, mas basicamente, eu usei o .equals pq ele vai olhar
                        //o user digitou X valor (Em cnpjBusca) qual o ID que tá guardado em cnpjs que possuí esse valor ?

                        for (int i = 0; i < totalInstituicoes; i++) {
                            if (cnpjs[i].equals(cnpjBusca)) {
                                posicaoInstituicao = i;
                            }
                        }

                        if (posicaoInstituicao == -1) {
                            System.out.println("Instituição nao encontrada.");

                        } else if (!statusInstituicoes[posicaoInstituicao]
                                .equals("APROVADA")) {

                            System.out.println("Instituicao ainda nao foi aprovada.");

                            //ué biel mas ce tá procurando por "APROVADA"
                            //tem o !, o ! inverte o valor, então ele tá procurando pra ver se=
                            // (comando ao contrário:) a instituição ID X NÃO está como "Aprovada" ? Se sim, não foi aprovado.

                        } else {
                            int opInst = -1;

                            do {
                                System.out.println("\nBem-vinda(o), " +
                                        nomesInstituicoes[posicaoInstituicao]);
                                System.out.println("1 - Publicar alerta");
                                System.out.println("2 - Consultar meus alertas");
                                System.out.println("0 - Sair");
                                System.out.print("Escolha: ");

                                opInst = sc.nextInt();
                                sc.nextLine();

                                // PUBLICAR ALERTA
                                if (opInst == 1) {

                                    System.out.print("Cidade da campanha: ");
                                    cidadesAlertas[totalAlertas] = sc.nextLine();

                                    System.out.print("Local/endereco da campanha: ");
                                    locaisAlertas[totalAlertas] = sc.nextLine();

                                    System.out.println("Tipo sanguíneo solicitado:");
                                    System.out.println("1 - A+  2 - A-  3 - B+  4 - B-");
                                    System.out.println("5 - AB+ 6 - AB- 7 - O+ 8 - O-");
                                    System.out.print("Escolha: ");

                                    int tipo = sc.nextInt();
                                    sc.nextLine();

                                    if (tipo == 1) tiposSolicitados[totalAlertas] = "A+";
                                    else if (tipo == 2) tiposSolicitados[totalAlertas] = "A-";
                                    else if (tipo == 3) tiposSolicitados[totalAlertas] = "B+";
                                    else if (tipo == 4) tiposSolicitados[totalAlertas] = "B-";
                                    else if (tipo == 5) tiposSolicitados[totalAlertas] = "AB+";
                                    else if (tipo == 6) tiposSolicitados[totalAlertas] = "AB-";
                                    else if (tipo == 7) tiposSolicitados[totalAlertas] = "O+";
                                    else tiposSolicitados[totalAlertas] = "O-";

                                    System.out.print("Link da campanha: ");
                                    linksAlertas[totalAlertas] = sc.nextLine();

                                    idsAlertas[totalAlertas] = totalAlertas + 1;
                                    idsInstituicoesAlertas[totalAlertas] =
                                            idsInstituicoes[posicaoInstituicao];
                                    datasPublicacao[totalAlertas] = LocalDate.now();

                                    //esse localdate é foda pra krl, ele vai botar a data de hoje AUTOMATICAMENTE

                                    System.out.println("Alerta publicado! ID: " +
                                            idsAlertas[totalAlertas]);

                                    totalAlertas++;
                                }

                                // CONSULTAR ALERTAS DA INSTITUICAO
                                else if (opInst == 2) {

                                    int encontrou = 0;

                                    for (int i = 0; i < totalAlertas; i++) {
                                        if (idsInstituicoesAlertas[i] ==
                                                idsInstituicoes[posicaoInstituicao]) {

                                            encontrou++;

                                            System.out.println("\nAlerta " +
                                                    idsAlertas[i]);
                                            System.out.println("Cidade: " +
                                                    cidadesAlertas[i]);
                                            System.out.println("Local: " +
                                                    locaisAlertas[i]);
                                            System.out.println("Tipo: " +
                                                    tiposSolicitados[i]);
                                            System.out.println("Link: " +
                                                    linksAlertas[i]);
                                        }
                                    }

                                    if (encontrou == 0) {
                                        System.out.println("Nenhum alerta publicado.");
                                    }
                                }

                            } while (opInst != 0);
                        }
                    }

                } while (opcaoInstituicao != 0);
            }

            // AREA DO ADMINISTRADOR
            else if (opcao == 3) {

                System.out.print("Senha do administrador: ");
                String senha = sc.nextLine();

                //notem que o .equals sempre vai comparar e ver se tá como devia estar, expliquei melhor em instituicao

                if (senha.equals(SENHA_ADMIN)) {

                    int opcaoAdmin = -1;

                    do {
                        System.out.println("\n======= AREA DO ADMINISTRADOR =======");
                        System.out.println("1 - Listar instituições pendentes");
                        System.out.println("2 - Aprovar instituição");
                        System.out.println("3 - Rejeitar instituição");
                        System.out.println("4 - Listar todas as instituições");
                        System.out.println("0 - Voltar");
                        System.out.print("Escolha: ");

                        opcaoAdmin = sc.nextInt();
                        sc.nextLine();

                        // LISTAR PENDENTES
                        if (opcaoAdmin == 1) {

                            int encontrou = 0;

                            for (int i = 0; i < totalInstituicoes; i++) {
                                if (statusInstituicoes[i].equals("PENDENTE")) {
                                    encontrou++;

                                    System.out.println("ID: " +
                                            idsInstituicoes[i] + " | " +
                                            nomesInstituicoes[i] + " | " +
                                            cnpjs[i]);
                                }
                            }

                            if (encontrou == 0) {
                                System.out.println("Nenhuma instituição pendente.");
                            }
                        }

                        // APROVAR OU REJEITAR

                        //acho que isso o Jardel já mostrou, mas caso se esqueceram o || = ou
                        // o && = e . E não tem como X ser 1 E 2. X pode ser 1 OU 2
                        else if (opcaoAdmin == 2 || opcaoAdmin == 3) {

                            System.out.print("ID da instituição: ");
                            int idBusca = sc.nextInt();
                            sc.nextLine();

                            int posicao = -1;

                            for (int i = 0; i < totalInstituicoes; i++) {
                                if (idsInstituicoes[i] == idBusca) {
                                    posicao = i;
                                }
                                //explicando de novo: se o usuário digitar um idBusca == (IGUAL) a um id cadastrado de inst
                                // a posição que usaremos a seguir vai virar o numero de array da instituição
                            }

                            if (posicao == -1) {
                                System.out.println("Instituição não encontrada.");

                            } else if (!statusInstituicoes[posicao]
                                    .equals("PENDENTE")) {

                                System.out.println("Essa instituição não está pendente.");

                                //não esqueçam sempre do !

                            } else if (opcaoAdmin == 2) {

                                statusInstituicoes[posicao] = "APROVADA";
                                System.out.println("Instituição aprovada!");

                            } else {

                                statusInstituicoes[posicao] = "REJEITADA";
                                System.out.println("Instituição rejeitada.");
                            }
                        }

                        // LISTAR TODAS
                        else if (opcaoAdmin == 4) {

                            for (int i = 0; i < totalInstituicoes; i++) {

                                System.out.println("\nID: " +
                                        idsInstituicoes[i]);
                                System.out.println("Nome: " +
                                        nomesInstituicoes[i]);
                                System.out.println("CNPJ: " +
                                        cnpjs[i]);
                                System.out.println("Tipo: " +
                                        tiposInstituicoes[i]);
                                System.out.println("Cidade: " +
                                        cidadesInstituicoes[i]);
                                System.out.println("Status: " +
                                        statusInstituicoes[i]);
                            }
                        }

                    } while (opcaoAdmin != 0);

                } else {
                    System.out.println("Senha incorreta.");
                }
            }

            // REGRAS PARA DOACAO
            else if (opcao == 4) {

                int opcaoRegras = -1;

                do {
                    System.out.println("\n======= REGRAS PARA DOAÇÃO =======");
                    System.out.println("1 - Requisitos básicos");
                    System.out.println("2 - Impedimentos temporários");
                    System.out.println("3 - Intervalo entre doações");
                    System.out.println("0 - Voltar");
                    System.out.print("Escolha: ");

                    opcaoRegras = sc.nextInt();
                    sc.nextLine();

                    if (opcaoRegras == 1) {
                        System.out.println("- Estar em boas condições de saude.");
                        System.out.println("- Estar alimentado e hidratado.");
                        System.out.println("- Apresentar documento oficial com foto.");
                        System.out.println("- O peso mínimo geralmente exigido é 50 kg.");
                        System.out.println("- Confirme os critérios completos com o hemocentro.");

                    } else if (opcaoRegras == 2) {
                        System.out.println("Febre, gripe, alguns procedimentos, vacinas e outros fatores");
                        System.out.println("podem impedir temporariamente a doação.");
                        System.out.println("O prazo depende da situação e da avaliação do hemocentro.");

                    } else if (opcaoRegras == 3) {
                        System.out.println("O intervalo mínimo entre as doações é de 90 dias.");
                        System.out.println("A triagem do hemocentro determina se a pessoa pode ou não doar.");
                    }

                } while (opcaoRegras != 0);
            }

            else if (opcao == 0) {
                System.out.println("Obrigado por utilizar o Alerta Vida!");
            }

            else {
                System.out.println("Opção inválida.");
            }

        } while (opcao != 0);

        sc.close();
    }

    // =================================================================================
    // MODO WEB (HTML)
    // Tudo daqui pra baixo é NOVO e serve só pro site conversar com os arrays lá de cima.
    // Continua sem classes: só variáveis static e métodos static, igual ao resto do arquivo.
    //
    // Como funciona (resumo): o navegador pede  http://localhost:8080/api/...  o servidor
    // lê o pedido, mexe nos MESMOS arrays do terminal e devolve a resposta em JSON.
    // O servidor atende um pedido por vez, então os arrays nunca são mexidos ao mesmo tempo.
    // =================================================================================

    static final String[] TIPOS_SANGUINEOS = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
    static final int IDADE_MINIMA = 16;
    static final int IDADE_MAXIMA = 69;

    //cada método "rota" devolve o JSON e deixa o código HTTP (200, 400, 404...) nessa variável
    static int statusHttp = 200;

    //posição atual do leitor de JSON (explicado em lerJson)
    static int posJson = 0;

    //pasta onde estão o index.html, css e js
    static Path pastaEstatica = null;

    // ---------------------------------------------------------------------------------
    // SERVIDOR
    // ---------------------------------------------------------------------------------

    static void iniciarServidorWeb(String[] args) {

        //procura a pasta do site. Se estiver em outro lugar: java Main --web --static=C:\caminho\da\pasta
        String[] candidatas = {"static", "src/main/resources/static", "alertavida/src/main/resources/static"};

        for (String arg : args) {
            if (arg.startsWith("--static=")) {
                candidatas = new String[]{arg.substring(9)};
            }
        }

        for (String candidata : candidatas) {
            Path caminho = Path.of(candidata).toAbsolutePath().normalize();
            if (Files.isRegularFile(caminho.resolve("index.html"))) {
                pastaEstatica = caminho;
                break;
            }
        }

        try {
            //getLoopbackAddress = só este computador acessa (localhost). Importante porque o admin não tem senha na web.
            HttpServer servidor = HttpServer.create(
                    new InetSocketAddress(InetAddress.getLoopbackAddress(), 8080), 0);

            servidor.createContext("/", troca -> atenderPedido(troca));
            servidor.start();

            System.out.println("\n=================================");
            System.out.println("  ALERTA VIDA - SITE NO AR");
            System.out.println("  Abra: http://localhost:8080/");
            if (pastaEstatica == null) {
                System.out.println("  ATENCAO: pasta do site nao encontrada (index.html).");
                System.out.println("  Rode com: --web --static=CAMINHO_DA_PASTA");
            } else {
                System.out.println("  Site: " + pastaEstatica);
            }
            System.out.println("  Para parar: botao vermelho do IntelliJ (ou Ctrl+C)");
            System.out.println("=================================");

        } catch (IOException e) {
            System.out.println("Nao foi possivel iniciar o servidor (a porta 8080 ja esta em uso?): " + e.getMessage());
        }
    }

    //decide se o pedido é da API (/api/...) ou de um arquivo do site
    static void atenderPedido(HttpExchange troca) {
        try {
            String caminho = troca.getRequestURI().getPath();

            if (caminho.startsWith("/api/")) {
                String corpo = new String(troca.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                statusHttp = 200;
                String resposta;

                try {
                    //"/api/doadores/3/alertas" vira ["doadores", "3", "alertas"]
                    String[] partes = caminho.substring(5).split("/");
                    resposta = rotearApi(troca.getRequestMethod(), partes, troca.getRequestURI().getRawQuery(), corpo);
                } catch (Exception e) {
                    //qualquer erro inesperado vira uma resposta de erro, nunca derruba o servidor
                    e.printStackTrace();
                    resposta = erro(500, "Erro interno no servidor.");
                }

                enviar(troca, statusHttp, "application/json; charset=utf-8", resposta.getBytes(StandardCharsets.UTF_8));
            } else {
                servirArquivo(troca, caminho);
            }
        } catch (IOException e) {
            //o navegador fechou a conexão no meio: não tem o que fazer
        } finally {
            troca.close();
        }
    }

    static void enviar(HttpExchange troca, int status, String tipo, byte[] dados) throws IOException {
        troca.getResponseHeaders().set("Content-Type", tipo);
        troca.getResponseHeaders().set("Cache-Control", "no-cache");
        troca.sendResponseHeaders(status, dados.length == 0 ? -1 : dados.length);

        if (dados.length > 0) {
            try (OutputStream saida = troca.getResponseBody()) {
                saida.write(dados);
            }
        }
    }

    //entrega index.html, css e js. O teste startsWith impede pedir arquivos fora da pasta do site (../../)
    static void servirArquivo(HttpExchange troca, String caminho) throws IOException {
        if (!troca.getRequestMethod().equals("GET")) {
            enviar(troca, 405, "text/plain; charset=utf-8", "Metodo nao permitido".getBytes(StandardCharsets.UTF_8));
            return;
        }

        if (caminho.equals("/")) {
            caminho = "/index.html";
        }

        Path arquivo = null;

        if (pastaEstatica != null) {
            try {
                arquivo = pastaEstatica.resolve(caminho.substring(1)).normalize();
            } catch (InvalidPathException e) {
                arquivo = null;
            }
        }

        if (arquivo == null || !arquivo.startsWith(pastaEstatica) || !Files.isRegularFile(arquivo)) {
            enviar(troca, 404, "text/plain; charset=utf-8", "Arquivo nao encontrado".getBytes(StandardCharsets.UTF_8));
            return;
        }

        String nome = arquivo.getFileName().toString().toLowerCase();
        String tipo = "application/octet-stream";

        if (nome.endsWith(".html")) tipo = "text/html; charset=utf-8";
        else if (nome.endsWith(".css")) tipo = "text/css; charset=utf-8";
        else if (nome.endsWith(".js")) tipo = "text/javascript; charset=utf-8";
        else if (nome.endsWith(".json")) tipo = "application/json; charset=utf-8";
        else if (nome.endsWith(".svg")) tipo = "image/svg+xml";
        else if (nome.endsWith(".png")) tipo = "image/png";
        else if (nome.endsWith(".ico")) tipo = "image/x-icon";

        enviar(troca, 200, tipo, Files.readAllBytes(arquivo));
    }

    // ---------------------------------------------------------------------------------
    // ROTAS DA API (os endereços que o HTML chama)
    // ---------------------------------------------------------------------------------

    static String rotearApi(String metodo, String[] p, String query, String corpo) {
        String recurso = p[0];

        if (recurso.equals("doadores")) return rotaDoadores(metodo, p, corpo);
        if (recurso.equals("instituicoes")) return rotaInstituicoes(metodo, p, query, corpo);
        if (recurso.equals("admin")) return rotaAdmin(metodo, p, query);
        if (recurso.equals("regras") && metodo.equals("GET")) return jsonRegras();

        return erro(404, "Rota não encontrada.");
    }

    static String rotaDoadores(String metodo, String[] p, String corpo) {

        // POST /api/doadores = cadastrar (opção 1 da Área do Doador)
        if (p.length == 1) {
            if (metodo.equals("POST")) return cadastrarDoadorWeb(corpo);
            return erro(405, "Método não permitido.");
        }

        //daqui pra baixo o endereço tem um ID: /api/doadores/3...
        int id = lerId(p[1]);
        if (id == -1) return erro(400, "Parâmetro inválido na URL.");

        int pos = posicaoDoador(id);
        if (pos == -1) return erro(404, "Doador não encontrado.");

        if (p.length == 2 && metodo.equals("GET")) return jsonFicha(pos);                       // opção 2
        if (p.length == 2 && metodo.equals("PUT")) return atualizarDoadorWeb(pos, corpo);        // opção 3
        if (p.length == 3 && p[2].equals("ultima-doacao") && metodo.equals("PUT")) return registrarDoacaoWeb(pos, corpo); // opção 4
        if (p.length == 3 && p[2].equals("alertas") && metodo.equals("GET")) return jsonAlertasCompativeis(pos);        // opção 5

        return erro(404, "Rota não encontrada.");
    }

    static String rotaInstituicoes(String metodo, String[] p, String query, String corpo) {

        // POST /api/instituicoes = cadastrar instituição
        if (p.length == 1) {
            if (metodo.equals("POST")) return cadastrarInstituicaoWeb(corpo);
            return erro(405, "Método não permitido.");
        }

        // GET /api/instituicoes/buscar?cnpj=... = "acessar instituição" pelo CNPJ
        if (p.length == 2 && p[1].equals("buscar") && metodo.equals("GET")) {
            return buscarInstituicaoPorCnpjWeb(parametroQuery(query, "cnpj"));
        }

        int id = lerId(p[1]);
        if (id == -1) return erro(400, "Parâmetro inválido na URL.");

        int pos = posicaoInstituicao(id);
        if (pos == -1) return erro(404, "Instituição não encontrada.");

        if (p.length == 2 && metodo.equals("GET")) return jsonInstituicao(pos);
        if (p.length == 3 && p[2].equals("alertas") && metodo.equals("GET")) return jsonAlertasDaInstituicao(pos);
        if (p.length == 3 && p[2].equals("alertas") && metodo.equals("POST")) return publicarAlertaWeb(pos, corpo);

        return erro(404, "Rota não encontrada.");
    }

    // /api/admin/instituicoes... = Área do Administrador
    // (no terminal tem a senha SENHA_ADMIN; o site não pede senha, por isso o servidor só aceita este computador)
    static String rotaAdmin(String metodo, String[] p, String query) {
        if (p.length < 2 || !p[1].equals("instituicoes")) return erro(404, "Rota não encontrada.");

        // GET /api/admin/instituicoes?todas=true|false = opções 1 e 4
        if (p.length == 2 && metodo.equals("GET")) {
            return jsonListaInstituicoes("true".equals(parametroQuery(query, "todas")));
        }

        // POST /api/admin/instituicoes/3/aprovar  ou  /rejeitar = opções 2 e 3
        if (p.length == 4 && metodo.equals("POST") && (p[3].equals("aprovar") || p[3].equals("rejeitar"))) {
            int id = lerId(p[2]);
            if (id == -1) return erro(400, "Parâmetro inválido na URL.");

            int pos = posicaoInstituicao(id);
            if (pos == -1) return erro(404, "Instituição não encontrada.");

            //mesma regra do terminal: só mexe em quem está PENDENTE
            if (!statusInstituicoes[pos].equals("PENDENTE")) {
                return erro(409, "Essa instituição não está pendente.");
            }

            if (p[3].equals("aprovar")) {
                statusInstituicoes[pos] = "APROVADA";
            } else {
                statusInstituicoes[pos] = "REJEITADA";
            }

            return jsonInstituicao(pos);
        }

        return erro(404, "Rota não encontrada.");
    }

    // ---------------------------------------------------------------------------------
    // AÇÕES (a mesma lógica do terminal, mas lendo dados do JSON em vez do Scanner)
    // ---------------------------------------------------------------------------------

    static String cadastrarDoadorWeb(String corpo) {
        HashMap<String, String> d = lerJson(corpo);
        if (d == null) return erro(400, "Dados enviados em formato inválido. Confira datas e campos.");

        String nome = limpar(d.get("nome"));
        String cidade = limpar(d.get("cidade"));
        String tipo = tipoSanguineoValido(d.get("tipoSanguineo"));
        LocalDate nascimento = lerData(d.get("dataNascimento"));

        String problema = validarFicha(nome, cidade, tipo);
        if (problema != null) return erro(400, problema);

        if (nascimento == null) return erro(400, "Data de nascimento inválida.");
        if (nascimento.isAfter(LocalDate.now())) return erro(400, "Data de nascimento não pode ser futura.");

        int idade = Period.between(nascimento, LocalDate.now()).getYears();
        if (idade < IDADE_MINIMA || idade > IDADE_MAXIMA) {
            return erro(400, "Idade fora da faixa de doação (" + IDADE_MINIMA + " a " + IDADE_MAXIMA + " anos).");
        }

        //os arrays têm 999 posições: se encher, avisa em vez de dar erro
        if (totalDoadores >= idsDoadores.length) return erro(409, "Limite de doadores atingido.");

        nomes[totalDoadores] = nome;
        nascimentos[totalDoadores] = nascimento;
        cidades[totalDoadores] = cidade;
        tiposSanguineos[totalDoadores] = tipo;
        idsDoadores[totalDoadores] = totalDoadores + 1;
        ultimasDoacoes[totalDoadores] = null;

        totalDoadores++;

        statusHttp = 201;
        return "{\"id\":" + idsDoadores[totalDoadores - 1] + ",\"nome\":" + js(nome) + "}";
    }

    static String atualizarDoadorWeb(int pos, String corpo) {
        HashMap<String, String> d = lerJson(corpo);
        if (d == null) return erro(400, "Dados enviados em formato inválido. Confira datas e campos.");

        String nome = limpar(d.get("nome"));
        String cidade = limpar(d.get("cidade"));
        String tipo = tipoSanguineoValido(d.get("tipoSanguineo"));

        String problema = validarFicha(nome, cidade, tipo);
        if (problema != null) return erro(400, problema);

        nomes[pos] = nome;
        cidades[pos] = cidade;
        tiposSanguineos[pos] = tipo;

        return jsonFicha(pos);
    }

    static String registrarDoacaoWeb(int pos, String corpo) {
        HashMap<String, String> d = lerJson(corpo);
        if (d == null) return erro(400, "Dados enviados em formato inválido. Confira datas e campos.");

        LocalDate dataDigitada = lerData(d.get("data"));

        if (dataDigitada == null) return erro(400, "Data inválida.");

        //mesma regra do terminal: data depois de hoje é inválida
        if (dataDigitada.isAfter(LocalDate.now())) return erro(400, "A data não pode estar no futuro.");

        ultimasDoacoes[pos] = dataDigitada;

        return jsonFicha(pos);
    }

    static String cadastrarInstituicaoWeb(String corpo) {
        HashMap<String, String> d = lerJson(corpo);
        if (d == null) return erro(400, "Dados enviados em formato inválido. Confira datas e campos.");

        String nome = limpar(d.get("nome"));
        String cidade = limpar(d.get("cidade"));
        String canal = limpar(d.get("canalOficial"));

        //o site manda o CNPJ com pontos e barra; deixamos só os números (o terminal pede 14 números)
        String cnpj = d.get("cnpj") == null ? "" : d.get("cnpj").replaceAll("\\D", "");

        String tipoRecebido = d.get("tipo") == null ? "" : d.get("tipo").strip().toUpperCase();
        String tipo;
        if (tipoRecebido.equals("HEMOCENTRO")) tipo = "Hemocentro";
        else if (tipoRecebido.equals("HOSPITAL")) tipo = "Hospital com hemoterapia";
        else return erro(400, "Tipo de instituição inválido.");

        if (nome.length() < 3 || nome.length() > 120) return erro(400, "Nome deve ter entre 3 e 120 caracteres.");
        if (cnpj.length() != 14) return erro(400, "CNPJ deve ter 14 numeros.");
        if (cidade.length() < 2 || cidade.length() > 60) return erro(400, "Cidade deve ter entre 2 e 60 caracteres.");
        if (canal.length() < 5 || canal.length() > 150) return erro(400, "Canal oficial deve ter entre 5 e 150 caracteres.");

        //o CNPJ é o "login" da instituição no site, então não pode repetir
        for (int i = 0; i < totalInstituicoes; i++) {
            if (cnpjs[i].equals(cnpj)) {
                return erro(409, "Já existe cadastro para este CNPJ.");
            }
        }

        if (totalInstituicoes >= idsInstituicoes.length) return erro(409, "Limite de instituições atingido.");

        nomesInstituicoes[totalInstituicoes] = nome;
        cnpjs[totalInstituicoes] = cnpj;
        tiposInstituicoes[totalInstituicoes] = tipo;
        cidadesInstituicoes[totalInstituicoes] = cidade;
        canaisOficiais[totalInstituicoes] = canal;
        idsInstituicoes[totalInstituicoes] = totalInstituicoes + 1;
        statusInstituicoes[totalInstituicoes] = "PENDENTE";

        totalInstituicoes++;

        statusHttp = 201;
        return jsonInstituicao(totalInstituicoes - 1);
    }

    //no terminal quem não está APROVADA nem entra; no site ela entra e vê o status (mas não consegue publicar)
    static String buscarInstituicaoPorCnpjWeb(String cnpjDigitado) {
        String cnpj = cnpjDigitado == null ? "" : cnpjDigitado.replaceAll("\\D", "");

        for (int i = 0; i < totalInstituicoes; i++) {
            if (cnpjs[i].equals(cnpj)) {
                return jsonInstituicao(i);
            }
        }

        return erro(404, "Instituição não encontrada.");
    }

    static String publicarAlertaWeb(int posInstituicao, String corpo) {

        //regra principal: só instituição APROVADA publica
        if (!statusInstituicoes[posInstituicao].equals("APROVADA")) {
            return erro(409, "Apenas instituições aprovadas podem publicar alertas.");
        }

        HashMap<String, String> d = lerJson(corpo);
        if (d == null) return erro(400, "Dados enviados em formato inválido. Confira datas e campos.");

        String local = limpar(d.get("local"));
        String tipo = tipoSanguineoValido(d.get("tipoSanguineo"));
        String link = d.get("link") == null ? "" : d.get("link").strip();

        //o site não pergunta a cidade da campanha: usamos a da instituição (se vier "cidade" no pedido, vale a dele)
        String cidade = limpar(d.get("cidade"));
        if (cidade.isEmpty()) {
            cidade = cidadesInstituicoes[posInstituicao];
        }

        if (local.length() < 3 || local.length() > 150) return erro(400, "Local deve ter entre 3 e 150 caracteres.");
        if (tipo == null) return erro(400, "Tipo sanguíneo inválido. Use A+, A-, B+, B-, AB+, AB-, O+ ou O-.");
        if (!link.startsWith("https://") || link.length() < 12 || link.contains(" ")) {
            return erro(400, "Link de agendamento deve ser uma URL https válida.");
        }
        if (totalAlertas >= idsAlertas.length) return erro(409, "Limite de alertas atingido.");

        cidadesAlertas[totalAlertas] = cidade;
        locaisAlertas[totalAlertas] = local;
        tiposSolicitados[totalAlertas] = tipo;
        linksAlertas[totalAlertas] = link;
        idsAlertas[totalAlertas] = totalAlertas + 1;
        idsInstituicoesAlertas[totalAlertas] = idsInstituicoes[posInstituicao];
        datasPublicacao[totalAlertas] = LocalDate.now();

        totalAlertas++;

        statusHttp = 201;
        int i = totalAlertas - 1;
        return "{\"id\":" + idsAlertas[i] + ",\"local\":" + js(locaisAlertas[i]) + ",\"tipo\":" + js(tiposSolicitados[i])
                + ",\"link\":" + js(linksAlertas[i]) + ",\"publicadoEm\":" + js(datasPublicacao[i].toString()) + "}";
    }

    // ---------------------------------------------------------------------------------
    // RESPOSTAS EM JSON (montadas na mão, texto simples)
    // ---------------------------------------------------------------------------------

    //ficha do doador + duas informações calculadas que o site usa: "pode doar hoje?" e "a partir de quando?"
    static String jsonFicha(int pos) {
        LocalDate ultima = ultimasDoacoes[pos];

        boolean podeDoarHoje = ultima == null ||
                ChronoUnit.DAYS.between(ultima, LocalDate.now()) >= INTERVALO_MINIMO_DIAS;

        String ultimaTexto = ultima == null ? "null" : js(ultima.toString());
        String proximaTexto = ultima == null ? "null" : js(ultima.plusDays(INTERVALO_MINIMO_DIAS).toString());

        return "{\"id\":" + idsDoadores[pos]
                + ",\"nome\":" + js(nomes[pos])
                + ",\"dataNascimento\":" + js(nascimentos[pos].toString())
                + ",\"cidade\":" + js(cidades[pos])
                + ",\"tipoSanguineo\":" + js(tiposSanguineos[pos])
                + ",\"ultimaDoacao\":" + ultimaTexto
                + ",\"podeDoarHoje\":" + podeDoarHoje
                + ",\"proximaDataPermitida\":" + proximaTexto + "}";
    }

    static String jsonInstituicao(int pos) {
        return "{\"id\":" + idsInstituicoes[pos]
                + ",\"nome\":" + js(nomesInstituicoes[pos])
                + ",\"cnpj\":" + js(formatarCnpj(cnpjs[pos]))
                + ",\"tipo\":" + js(tiposInstituicoes[pos])
                + ",\"cidade\":" + js(cidadesInstituicoes[pos])
                + ",\"canalOficial\":" + js(canaisOficiais[pos])
                + ",\"status\":" + js(statusInstituicoes[pos]) + "}";
    }

    static String jsonListaInstituicoes(boolean todas) {
        StringBuilder lista = new StringBuilder("[");
        int escritas = 0;

        for (int i = 0; i < totalInstituicoes; i++) {
            if (todas || statusInstituicoes[i].equals("PENDENTE")) {
                if (escritas > 0) lista.append(",");
                lista.append(jsonInstituicao(i));
                escritas++;
            }
        }

        return lista.append("]").toString();
    }

    //RF05: EXATAMENTE as mesmas 4 condições da opção 5 da Área do Doador
    //(tipo igual, cidade igual, instituição APROVADA e intervalo de 90 dias cumprido).
    //Diferença: aqui vai do último alerta pro primeiro, para o mais novo aparecer em cima.
    static String jsonAlertasCompativeis(int posDoador) {
        StringBuilder lista = new StringBuilder("[");
        int escritos = 0;

        for (int i = totalAlertas - 1; i >= 0; i--) {

            int posInstituicao = -1;

            for (int x = 0; x < totalInstituicoes; x++) {
                if (idsInstituicoes[x] == idsInstituicoesAlertas[i]) {
                    posInstituicao = x;
                }
            }

            if (posInstituicao == -1) {
                continue;
            }

            boolean tipoIgual = tiposSanguineos[posDoador].equals(tiposSolicitados[i]);
            boolean mesmaCidade = cidades[posDoador].equalsIgnoreCase(cidadesAlertas[i]);
            boolean aprovada = statusInstituicoes[posInstituicao].equals("APROVADA");
            boolean intervaloCumprido = ultimasDoacoes[posDoador] == null ||
                    ChronoUnit.DAYS.between(ultimasDoacoes[posDoador], LocalDate.now()) >= INTERVALO_MINIMO_DIAS;

            if (tipoIgual && mesmaCidade && aprovada && intervaloCumprido) {
                if (escritos > 0) lista.append(",");

                lista.append("{\"id\":").append(idsAlertas[i])
                        .append(",\"instituicao\":").append(js(nomesInstituicoes[posInstituicao]))
                        .append(",\"local\":").append(js(locaisAlertas[i]))
                        .append(",\"tipo\":").append(js(tiposSolicitados[i]))
                        .append(",\"link\":").append(js(linksAlertas[i]))
                        .append(",\"publicadoEm\":").append(js(datasPublicacao[i].toString()))
                        .append("}");

                escritos++;
            }
        }

        return lista.append("]").toString();
    }

    //opção 2 da Área da Instituição ("consultar meus alertas")
    static String jsonAlertasDaInstituicao(int posInstituicao) {
        StringBuilder lista = new StringBuilder("[");
        int escritos = 0;

        for (int i = totalAlertas - 1; i >= 0; i--) {
            if (idsInstituicoesAlertas[i] == idsInstituicoes[posInstituicao]) {
                if (escritos > 0) lista.append(",");

                lista.append("{\"id\":").append(idsAlertas[i])
                        .append(",\"local\":").append(js(locaisAlertas[i]))
                        .append(",\"tipo\":").append(js(tiposSolicitados[i]))
                        .append(",\"link\":").append(js(linksAlertas[i]))
                        .append(",\"publicadoEm\":").append(js(datasPublicacao[i].toString()))
                        .append("}");

                escritos++;
            }
        }

        return lista.append("]").toString();
    }

    //mesmos textos do menu "Regras para doação de sangue" do terminal
    static String jsonRegras() {
        String[] requisitos = {
                "Estar em boas condições de saúde.",
                "Estar alimentado e hidratado.",
                "Apresentar documento oficial com foto.",
                "O peso mínimo geralmente exigido é 50 kg.",
                "Confirme os critérios completos com o hemocentro."};

        String[] impedimentos = {
                "Febre, gripe, alguns procedimentos, vacinas e outros fatores podem impedir temporariamente a doação.",
                "O prazo depende da situação e da avaliação do hemocentro."};

        String[] intervalos = {
                "O intervalo mínimo entre as doações é de " + INTERVALO_MINIMO_DIAS + " dias.",
                "A triagem do hemocentro determina se a pessoa pode ou não doar."};

        return "{\"requisitosBasicos\":" + jsonLista(requisitos)
                + ",\"impedimentosTemporarios\":" + jsonLista(impedimentos)
                + ",\"intervalos\":" + jsonLista(intervalos) + "}";
    }

    static String jsonLista(String[] itens) {
        StringBuilder lista = new StringBuilder("[");

        for (int i = 0; i < itens.length; i++) {
            if (i > 0) lista.append(",");
            lista.append(js(itens[i]));
        }

        return lista.append("]").toString();
    }

    static String erro(int status, String mensagem) {
        statusHttp = status;
        return "{\"erro\":" + js(mensagem) + "}";
    }

    //coloca o texto entre aspas e "escapa" o que quebraria o JSON (aspas, barra, quebra de linha)
    static String js(String texto) {
        if (texto == null) return "null";

        StringBuilder saida = new StringBuilder("\"");

        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);

            if (c == '"') saida.append("\\\"");
            else if (c == '\\') saida.append("\\\\");
            else if (c == '\n') saida.append("\\n");
            else if (c == '\r') saida.append("\\r");
            else if (c == '\t') saida.append("\\t");
            else if (c < 0x20) saida.append(String.format("\\u%04x", (int) c));
            else saida.append(c);
        }

        return saida.append("\"").toString();
    }

    // ---------------------------------------------------------------------------------
    // LEITOR DE JSON
    // O site manda coisas como {"nome":"Ana","cidade":"Sete Lagoas"}. Este leitor só entende esse
    // formato simples (um objeto, sem listas dentro) e devolve um mapa chave -> valor.
    // ---------------------------------------------------------------------------------

    static HashMap<String, String> lerJson(String texto) {
        HashMap<String, String> campos = new HashMap<>();

        posJson = texto.indexOf('{');
        if (posJson == -1) return null;
        posJson++;

        while (true) {
            //pula espaços e vírgulas entre os campos
            while (posJson < texto.length() && (Character.isWhitespace(texto.charAt(posJson)) || texto.charAt(posJson) == ',')) {
                posJson++;
            }

            if (posJson >= texto.length() || texto.charAt(posJson) == '}') break;
            if (texto.charAt(posJson) != '"') return null;

            String chave = lerTextoJson(texto);

            while (posJson < texto.length() && Character.isWhitespace(texto.charAt(posJson))) posJson++;
            if (posJson >= texto.length() || texto.charAt(posJson) != ':') return null;
            posJson++;
            while (posJson < texto.length() && Character.isWhitespace(texto.charAt(posJson))) posJson++;
            if (posJson >= texto.length()) return null;

            String valor;

            if (texto.charAt(posJson) == '"') {
                valor = lerTextoJson(texto);
            } else {
                //número, true/false ou null: vai até a próxima vírgula ou chave
                int inicio = posJson;
                while (posJson < texto.length() && texto.charAt(posJson) != ',' && texto.charAt(posJson) != '}') posJson++;
                valor = texto.substring(inicio, posJson).trim();
                if (valor.equals("null")) valor = null;
            }

            campos.put(chave, valor);
        }

        return campos;
    }

    //le um texto entre aspas a partir de posJson (trata aspas, barra, quebra de linha e codigos unicode) e deixa posJson logo depois das aspas finais
    static String lerTextoJson(String texto) {
        StringBuilder lido = new StringBuilder();
        posJson++; // pula a aspa de abertura

        while (posJson < texto.length() && texto.charAt(posJson) != '"') {
            char c = texto.charAt(posJson);

            if (c == '\\' && posJson + 1 < texto.length()) {
                posJson++;
                char proximo = texto.charAt(posJson);

                if (proximo == 'n') lido.append('\n');
                else if (proximo == 't') lido.append('\t');
                else if (proximo == 'r') lido.append('\r');
                else if (proximo == 'u' && posJson + 4 < texto.length()) {
                    try {
                        lido.append((char) Integer.parseInt(texto.substring(posJson + 1, posJson + 5), 16));
                    } catch (NumberFormatException e) {
                        lido.append('?');
                    }
                    posJson += 4;
                } else lido.append(proximo);
            } else {
                lido.append(c);
            }

            posJson++;
        }

        posJson++; // pula a aspa de fechamento
        return lido.toString();
    }

    // ---------------------------------------------------------------------------------
    // FERRAMENTAS (validação e busca)
    // ---------------------------------------------------------------------------------

    //tira espaços das pontas e espaços duplicados no meio ("  Ana   Maria " -> "Ana Maria")
    static String limpar(String texto) {
        if (texto == null) return "";
        return texto.strip().replaceAll("\\s+", " ");
    }

    //mesmo estilo do try/catch de data do terminal: se não for data válida, devolve null
    //(o site manda AAAA-MM-DD, o formato padrão do LocalDate)
    static LocalDate lerData(String texto) {
        if (texto == null) return null;

        try {
            return LocalDate.parse(texto.strip());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    static int lerId(String texto) {
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    static String validarFicha(String nome, String cidade, String tipo) {
        if (nome.length() < 3 || nome.length() > 100) return "Nome deve ter entre 3 e 100 caracteres.";
        if (cidade.length() < 2 || cidade.length() > 60) return "Cidade deve ter entre 2 e 60 caracteres.";
        if (tipo == null) return "Tipo sanguíneo inválido. Use A+, A-, B+, B-, AB+, AB-, O+ ou O-.";
        return null; // null = tudo certo
    }

    //devolve o tipo no formato certo ("o+" -> "O+") ou null se não existir
    static String tipoSanguineoValido(String texto) {
        if (texto == null) return null;

        String procurado = texto.strip().toUpperCase();

        for (String tipo : TIPOS_SANGUINEOS) {
            if (tipo.equals(procurado)) {
                return tipo;
            }
        }

        return null;
    }

    static int posicaoDoador(int id) {
        for (int i = 0; i < totalDoadores; i++) {
            if (idsDoadores[i] == id) return i;
        }
        return -1;
    }

    static int posicaoInstituicao(int id) {
        for (int i = 0; i < totalInstituicoes; i++) {
            if (idsInstituicoes[i] == id) return i;
        }
        return -1;
    }

    //pega o valor de ?nome=valor na URL (e desfaz o %20, %2F etc.)
    static String parametroQuery(String query, String nome) {
        if (query == null) return null;

        for (String par : query.split("&")) {
            int igual = par.indexOf('=');

            if (igual > 0 && par.substring(0, igual).equals(nome)) {
                return URLDecoder.decode(par.substring(igual + 1), StandardCharsets.UTF_8);
            }
        }

        return null;
    }

    //12345678000199 -> 12.345.678/0001-99 (só para mostrar; o array guarda os 14 números)
    static String formatarCnpj(String cnpj) {
        if (cnpj.length() != 14) return cnpj;

        return cnpj.substring(0, 2) + "." + cnpj.substring(2, 5) + "." + cnpj.substring(5, 8)
                + "/" + cnpj.substring(8, 12) + "-" + cnpj.substring(12);
    }

}
