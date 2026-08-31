/**
 * Portas de entrada: o que o núcleo oferece ao mundo externo.
 *
 * <p>Uma interface por caso de uso, nomeada {@code <CasoDeUso>UseCase}. As implementações
 * ficam em {@code application.usecase} com sufixo {@code Impl} e são instanciadas
 * exclusivamente por {@code infrastructure.config.UseCaseConfig} — nenhum adapter deve
 * depender de um tipo concreto.
 */
package br.com.casamento.application.port.in;
