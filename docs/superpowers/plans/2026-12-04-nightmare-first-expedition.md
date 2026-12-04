# Primeira expedição ao Pesadelo

> Execução no laboratório com as rotas normais do Core e testes de regressão.

**Objetivo**  
Entregar um destino experimental com Pedra de Retorno, viagem validada pelo servidor, noite local e mineração abundante. A regra aprovada exige a pedra para entrar e consome uma na volta bem-sucedida.

**Arquitetura**  
O datapack separado registra o terreno. O Core reutiliza o registro de origem e a busca de chegada, acrescenta a restrição de travessia e apresenta o destino somente no perfil experimental. Os candidatos de terror têm homologação própria antes de entrar na dimensão.

**Sequência**

- [x] Provar que o catálogo experimental mostra o destino e nunca oferece a volta normal pelo Hub.
- [x] Registrar a Pedra de Retorno e restringir a travessia e o reaparecimento no servidor.
- [x] Preparar floresta escura, cavernas e veios adicionais em profundidades específicas no datapack.
- [x] Compilar, abrir mundo descartável, testar ida e volta com falhas e provar que a produção conserva os hashes anteriores.

**Critérios de revisão**

- Sem pedra ou com origem obstruída, a tentativa é recusada e mantém o estado anterior.
- Ao retornar com sucesso, o inventário perde uma pedra e a origem só fica utilizável uma vez.
- O perfil regular continua com seus destinos atuais. O experimento não edita saves existentes.
- Outros teleportes e Waystones não viram retorno alternativo no modo normal.
- Lua, escuridão, fauna e recursos experimentais ficam em seu próprio destino.
