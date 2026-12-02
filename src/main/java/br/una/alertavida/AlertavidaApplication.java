package br.una.alertavida;

import br.una.alertavida.model.Administrador;
import br.una.alertavida.service.AlertaService;
import br.una.alertavida.service.DoadorService;
import br.una.alertavida.service.InstituicaoService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.Clock;

@SpringBootApplication
public class AlertavidaApplication {

	public static void main(String[] args) {
		SpringApplication.run(AlertavidaApplication.class, args);
	}

	/** Roda uma vez ao subir: cria doadores, instituição e alertas fictícios. */
	@Bean
	CommandLineRunner demo(DoadorService doadores, InstituicaoService instituicoes,
						   AlertaService alertas, Administrador admin, Clock clock) {
		return args -> DadosDemo.carregar(doadores, instituicoes, alertas, admin, clock);
	}
}