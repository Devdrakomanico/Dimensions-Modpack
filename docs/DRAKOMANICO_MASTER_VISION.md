# DRAKOMANICO — Crônicas da Ruptura

Visão criativa de Drakomanico e Luna, recebida em 28/11/2026; síntese e avaliação técnica por Nox. **Estamos no Alpha. Este documento registra planejamento e não autoriza implementar os sistemas futuros.** Próxima atenção será decidida com o usuário. Nomes, mitologia, capítulos e níveis conceituais permanecem provisórios.

Atualização de29/11: recebida a **Fortaleza dos Quatro Selos** como primeira proposta de dungeon autoral. Foi avaliado um corte menor para o Alpha, com dois puzzles, encontros finitos e chefe provisório. [Visão original, arquitetura, planta e critérios de validação](dungeons/FORTALEZA_DOS_QUATRO_SELOS_ALFA.md). Estado: **planejamento técnico e artístico; construção/runtime não iniciados**. A fortaleza completa permanece expansão futura; esse corte não implica implementar todas as dungeons do Beta.

Esta é uma síntese organizada, não uma transcrição literal do documento do chat. Mantém a documentação operacional existente como referência para execução e evidência.

Atualização de01/12/2026: recebidos seis volumes da direção artística daLuna e a proposta de identidade **DIMENSIONAL — Crônicas da Ruptura**, com Drakomanico como assinatura. [Auditoria, ferramentas, três propostas de Forja e gates](art/LUNA_ART_PACK_01_RECEPCAO.md). Sem implantação/renomeação automática. [Mo’ Bends / Animation Integration Core](research/DIMENSIONAL_ANIMATION_INTEGRATION_CORE.md) adicionado como investigação futura; alphaForge1.20.1 encontrada, sem instalação ou compatibilidade homologada. O texto de artes marciais/manoplas/chefes foi preservado como backlog por lotes, não instalação indiscriminada.

Correção de estado posterior ao planejamento de29/11: a Fortaleza já possui construção de laboratório e provas parciais de conclusão, dimensão e proteção; ver [proteção Alpha](dungeons/FORTALEZA_PROTECAO_ALFA.md). Isso não representa implantação no mundo principal ou uma engine completa de instâncias. O pacote artístico usa baseline histórico anterior a esses ensaios.

## Direção permanente

Construir um RPG autoral sobre Minecraft: action RPG, builds, progressão, equipamentos evolutivos, habilidades, construção, exploração, companheiros, montarias, narrativa, cooperação e PvP consensual. Referências: Diablo II, Path of Exile 2, Skyrim, God of War, Lost Ark, Hytale, Dark Souls, SAO, Solo Leveling, MMORPGs e terror psicológico.

Preservar geometria Minecraft e identidade dark fantasy: preto/carmesim/dourado envelhecido, metal escurecido, pedra, dragões, runas, raridades, interfaces elegantes, animações e sons próprios. Usar biblioteca visual/DEVKIT e componentes funcionais separados.

Qualidade antes de quantidade. Aproveitar mods adequados; integrar sistemas desconectados; produzir conteúdo próprio quando houver necessidade. Reduzir busca indiscriminada de mods. Não duplicar XP, atributos, raridade ou inventários, reconstruir sistemas funcionais ou antecipar infraestrutura especulativa. Conteúdo offline, ferramentas gratuitas e desempenho por evidência.

## Estado real e classificação

Revisão estática das fontes atuais do Core 0.10.0 e dos registros operacionais em 28/11. Referência instalada registrada: 83 JARs; não foi refeita auditoria de hashes/runtime nesta rodada. “Implementada” refere-se ao corte descrito, não a homologação integral. Estado técnico e prioridade são classificações independentes.

| Funcionalidade | Estado técnico | Classificação de planejamento |
| --- | --- | --- |
| Perfil, XP, atributos, especialização | Implementada; um personagem por conta/save | Prioridade do Alpha: consolidar; multichar e transferência entre saves não entregues |
| Armas/armaduras, nível, XP, raridades, afixo, Forja e runas | Implementada no corte 0.10.0; aguardando testes visuais/LAN/balanço | Prioridade do Alpha |
| Inventário, Catálogo, Hub e controles | Parcialmente implementada; acabamento/validações pendentes | Prioridade do Alpha |
| Ares HUD + complementos Core e Atlas/JourneyMap | Integração implementada; aguardando validações específicas | Prioridade do Alpha; preservar privacidade/dados reais |
| Bestiário/Pet Vault/SWEM/Saint's Dragons | Parcialmente implementada em alfa; aguardando GUI/LAN | Prioridade do Alpha; coleção nativa não é multichar independente |
| Ruptura Carmesim | Implementada como protótipo fixo; coop/derrota/balanço pendentes | Prioridade do Alpha: consolidar; variedade no Beta |
| Skin escolhida via CustomSkinLoader | Implementada como skin | Não equivale ao criador modular |
| Nome/salvamento de personagem | Implementada em protótipo0.11.0; aguardandoGUI/LAN | Exceção mínima autorizada posteriormente: F6→Personagem, usa perfil existente porowner/save; guia PERSONAGEM_ALFA_0.11.0.txt |
| Criador modular de aparência | Não implementada | Prioridade do Alpha: prova visual antes de cosméticos/editor amplo; continua futuro |
| Transmog, catálogo cosmético amplo e laboratório avançado | Não implementada | Planejada para versões futuras |
| Aventura protegida e Developer Mode próprio | Não implementada | Prioridade do Alpha, sem modificar mundos antigos silenciosamente |
| Raven, narrativa, diálogos, missões e troca | Não implementada | Prioridade do Alpha: fundação mínima; campanha extensa no Beta |
| Duelo dimensional sem apostas | Não implementada | Prioridade do Alpha após regras/recuperação |
| Custódia de apostas virtuais | Não implementada | Expansão do Alpha após validar duelo |
| Rankings, equipes, torneios, espectadores e várias arenas | Não implementada | Planejada para versões futuras |
| Rupturas variadas, dungeons e Vilas Poderosas autorais | Não implementada no escopo descrito | Planejada para o Beta; estruturas externas não equivalem ao conteúdo autoral |
| Fortaleza dos Quatro Selos — corte reduzido | Proposta de autoria e arquitetura avaliada em29/11; cinco ambientes, dois puzzles; sem runtime | Candidata ao Alpha em laboratório exclusivo; versão monumental e outros dois puzzles como expansão |
| Pesadelo, Malgrath e Horror Director | Não implementada | Planejada para o Beta; detalhes em avaliação |
| Kill Shatter | Instalado como candidato, aguardando validação visual | Crimson Impact próprio é conceito em avaliação |
| Diagnóstico de performance | Parcialmente implementada/documentada | Prioridade transversal; novos cenários de stress ainda são planejamento |

Fontes verificadas: `ProfileStore`/`CharacterProfile`, `ProgressionRules`, `RpgSystem`, pacotes `gear`, `companions`, `adventure`, `atlas` e `client`; `HubNavigation`, `HubTheme`, `LegacyHubScreen`. Busca nas fontes Java não encontrou serviços próprios de Raven, narrativa, duelo, transmog ou proteção de modo de aventura. Isso não é auditoria exaustiva de todos os mods externos.

## A Origem da Lenda — personagem

Visão: modelo corporal, pele, cabelos/cores, olhos, sobrancelhas, barba, expressões, cicatrizes, tatuagens, runas, máscaras, chifres, roupas/sobretudos/capas, colares/cintos/botas/acessórios, presets e cosméticos desbloqueáveis. Alpha: conjunto pequeno representativo e preset oficial Drakomanico; quantidades a definir conforme custo artístico/técnico.

Editor: categorias à esquerda, personagem 3D real ao centro, opções/miniaturas/cores à direita; rotação, zoom, confirmação e persistência. Aparência separada dos atributos. Nenhum cosmético altera hitbox, alcance, dano ou velocidade; transmog ampliado fica para depois.

Sugestão técnica: catálogo de IDs estáveis e paletas, aparência versionada por UUID do personagem, validação no servidor e sincronização por mudança/entrada de observadores. Um contrato comum de aparência com adaptadores de renderização, sem prometer que uma única malha funciona automaticamente em todos os renderizadores.

Antes de produzir catálogo: cabelo/máscara e peça articulada representativa em vanilla/Epic Fight, WoM, ParCool, magia, Curios/Artifacts, armadura, SWEM/dragões, primeira/terceira pessoa, inventário/editor e multiplayer. Sobretudos têm risco maior que cores/peças presas à cabeça. Regras explícitas de ocultação/clipping e fallback. Laboratório completo de reprodução/pausa/articulações/captura só quando DEVKIT e testes essenciais forem insuficientes.

## Escolha da aventura e autorização

Sobrevivência RPG ou Criativo pertence ao mundo. Preservar LAN cooperativa sem habilitar cheats, trocar modo ou conceder permissões em aventuras protegidas. Sem migração silenciosa dos saves existentes.

Proposta: política persistida por mundo, aplicada no servidor; UI reflete a política. Developer Mode desativado por padrão na distribuição, configuração explícita e responsáveis/testadores autorizados. `/drako dev enable`, `creative`, `survival` e `benchmark` são exemplos conceituais, não comandos entregues.

Nome offline não comprova identidade; autorização por UUID depende da autenticação da sessão. Definir isso antes de prometer proteção forte em LAN offline. Controle integral dos arquivos permite alterar o próprio ambiente; proteção se destina à experiência normal. Não impor restrições novas durante os testes atuais por surpresa.

## Universo, Ressonantes e Raven

Rupturas conectam realidades que resistiram, foram destruídas ou corrompidas. Caos Primordial é hipótese mitológica, não cânone fechado. Protagonista não precisa ser o único escolhido. Ressonantes vivem aventuras próprias e estabelecem comunicação mental/dimensional para informação, ajuda, comércio, afinidade e missões.

Conexão Dimensional/Rede dos Ressonantes no Hub: retrato, nome, universo, descrição, histórico, diálogos, missões, ofertas, objetivos, recompensas e afinidade. Universos narrativos não exigem dimensões físicas. NPCs/vilas complementam o sistema.

Raven será o primeiro contato; aparência/personalidade ainda a definir. Lyra (magia), Aldric (cavaleiro/líder), Nyx (sobrevivência/ocultismo), Kael (forja/engenharia) e Seraphina (cura/espiritualidade) são sugestões futuras. Personagens poderão evoluir em suas histórias, em vez de serem comerciantes estáticos.

Alpha proposto: mensagem de apresentação → objetivo rastreável → recompensa → nova mensagem → troca fixa. Poucos diálogos/missões, progresso persistente e notificações discretas, como uma presença familiar na mente. Jogador consulta Hub quando quiser; não abrir telas à força. Diálogos escritos previamente, offline/localizáveis, sem IA/API em gameplay.

## Fundação narrativa e comércio

Proposta orientada a dados: IDs estáveis para personagens, falas, condições, objetivos, escolhas e recompensas; JSON/datapacks quando adequados. Definições separadas de progresso versionado por personagem/save. Catálogo permitido de condições/ações, sem scripts arbitrários apenas para editar diálogos. Validar definições antes de reload; conteúdo removido não apaga progresso silenciosamente.

Usar eventos semânticos de nível, morte confirmada de boss, descoberta, dimensão, evolução de equipamento e missão. Não varrer todos os objetivos por frame. Definir progresso individual/compartilhado antes da primeira missão coop.

Futuro: campanha/sidequests, investigação, coleta/entrega, caçada, comércio, resgate, puzzles, defesa, dungeons/bosses, coop, segredos, reputação, afinidade, escolhas e consequências; evitar exclusivamente contagens de abates/entregas.

Comércio inicial: poucas ofertas fixas. Servidor valida oferta, recursos e capacidade de entrega; consome e recompensa preservando stacks completos/NBT/raridade/nível/XP/encantamentos/atributos externos. Identificar transação e recuperação, impedir repetição/duplicação. Ledger da Ruptura é referência, não transação pronta de inventário entre arquivos. Futuro: armas/armaduras, materiais, grimórios, receitas/conhecimentos, ovos/companheiros autorizados, relíquias e moedas virtuais. Economia dinâmica/estoques globais ficam fora do Alpha.

## End e campanha conceitual

Dragão do End pode ser guardião territorial/aprisionado; cristais ligados a prisão/sobrevivência. Releitura autoral, sem alegar lore oficial nem alterar batalha atual. Derrotá-lo pode revelar ameaça maior; alternativas ao abate permanecem em avaliação.

Capítulos provisórios: Prólogo — O Despertar; I — Vozes Além do Mundo; II — As Realidades Fragmentadas; III — O Último Guardião; IV — A Guerra das Rupturas; V — O Reino dos Pesadelos; VI — A Convergência; VII — O Caos Primordial; Epílogo — Além do Infinito. Sem produção integral ou prazo artificial.

## Rupturas, dungeons e vilas

Rupturas futuras: tema, ambiente, inimigos/boss, objetivos, recompensa, nível recomendado, acesso e regras. Nível 50+ é hipótese de conteúdo avançado; não altera a arena atual e não impede Rupturas iniciais/intermediárias/secretas/coop/endgame. Recompensas: equipamentos evolutivos, artefatos, materiais, habilidades, cosméticos, companheiros/montarias autorizados e fragmentos dimensionais.

Hoje: arena compartilhada 31×31, uma onda + Ravager, retorno e 40 XP; não há instâncias paralelas ou escala automática. Futuro: preferir variar dados/encontros em arena reaproveitada antes de geração dinâmica. Instâncias, restauração, chunks e múltiplos grupos precisam desenho próprio; não copiar `RiftAdventure` para cada atividade.

Dungeons autorais combinam exploração/puzzles/portas/mecanismos/armadilhas/segredos/combatе/miniboss/boss e história. Algumas para 2–4 jogadores, requisitos explícitos e conteúdo solo preservado. Restrições locais para quebra, voo, magia, teleporte, parkour/montarias quando necessário; não desativar mobilidade globalmente para corrigir um puzzle.

Vilas Poderosas: pequenas vilas até fortalezas/centros comerciais; ferreiros, guildas, comerciantes, treinadores, guardas, curandeiros/arcanistas, contratáveis, estábulos/artesãos, missões/economia/reputação. Beta progressivo, sem sociedade autônoma complexa antecipada.

## Pesadelo, ambição e Malgrath — Beta

Espelho Distorcido: florestas mortas/retorcidas, vilas abandonadas, castelos corrompidos, montanhas/cavernas labirínticas, rios escuros, ruínas, neblina e céu sobrenatural. Avaliar equivalentes temáticos antes de duplicar a geografia bloco a bloco.

Regra essencial: criaturas e eventos de terror permanecem no Pesadelo. Auditar spawn natural/programado, eventos globais, portais/teleporte, domesticação/captura, Pet Vault/Bestiário/ovos, sons/perseguições/aparições/alucinações/efeitos/maldições. Limpar estado temporário ao sair, morrer, desconectar e recuperar sessão. Dano/recursos consumidos continuam; apenas recompensas autorizadas retornam. Mod sem isolamento confiável deve ficar fora ou receber integração suportada antes da inclusão.

Candidatos para pesquisa futura, sem confirmação de versão/licença/qualidade ou autorização de instalação: The Box of Horrors, Cave Dweller original/variantes/Evolved, The Man From The Fog, The Obsessed, The Rake: After Dark, Dreaded Hollow, The Anomaly, Silent World Horror, Born in the Void. Priorizar observação/tensão/perseguição ocasional e descanso. Excluir interferência destrutiva em arquivos, corrupção e fechamento deliberado do jogo.

Maldição da Ambição: cavernas mais ricas, profundidade associada a recompensa/perigo; superfície não oferece riqueza gratuita. Minérios vanilla/mods, multiplicadores/acesso/economia a balancear sem inutilizar mineração normal nem desorganizar distribuições existentes.

Som autoral: vento, sussurros, respiração, passos, metal, ecos, batimentos, corais/vozes e silêncio; volume/intensidade configuráveis. Horror Director futuro considera profundidade, tempo, mineração, combate, grupo e carga para alternar tensão/descanso, sem punir cada minério ou processar dimensão vazia continuamente.

Malgrath — Rei dos Pesadelos: nome/aparência provisórios, boss conceitual nível 100, inteligente/majestoso, coroa/armadura/manto escuros, olhos carmesim, voz grave/presença contida. Primeira manifestação sem combate obrigatório: silêncio/neblina/observadores/silhueta/câmera/aviso/desaparecimento, com proteção, opção de pular e restauração de controles inclusive coop. Ideia do discurso: riqueza convida à ambição; profundezas escondem ameaças; procurar o trono quando estiver preparado. Texto definitivo a escrever.

Presença recorrente exclusivamente no Pesadelo. Batalha com telegráficos, espada/poderes/invocações, arena/ilusões/verdadeira forma; mecânicas antes de HP exagerado. Recompensas exclusivas: arma evolutiva, armadura, artefato, título, habilidade/cosmético. Eventual companheiro inspirado deve ser seguro, sem transportar o soberano hostil.

## Arena dos Desafiantes — PvP consensual

Cooperação é padrão. Desafio → aceitar/recusar → confirmar regras → registrar retorno → arena dimensional → contagem → combate → resultado → retorno seguro. Alpha começa com uma arena, sem aposta. PvP fora do contexto autorizado desativado por padrão, preservando PvE.

Servidor valida consentimento, participantes, origem do dano e estado da sessão; considerar Epic Fight, magias, projéteis, pets e efeitos indiretos. Derrota sem perda indevida exige resolver morte/respawn, curas/efeitos, companheiros/montarias e política de recuperação; cancelar um único evento não comprova cobertura de todos os mods. Definir empate/fuga/desistência/desconexão/reinício/timeout/retorno obstruído e isolamento entre duelos. Definir XP/loot por PvP para não criar farm de progressão.

Apostas posteriores: itens/recursos exclusivamente virtuais, opcionais e diferentes se ambos concordarem. Alteração invalida confirmações. Servidor reserva stacks completos, registra operação e entrega/estorno recuperáveis, preservando todos os dados externos. Vencedor recebe ambas as apostas; derrotado perde apenas o combinado. Sem dinheiro real/serviços financeiros. Custódia não é simplesmente remover e conceder itens sem recuperação de falha.

Futuro: regras para pets/montarias/consumíveis/magia/tempo/recuperação/equipamentos; arenas Coliseu Carmesim, Santuário das Runas, Floresta dos Exilados, Fortaleza Congelada, Templo Celestial, Abismo dos Condenados, Campos Dracônicos e Vazio Dimensional. Equipes/ranking/torneios/espectadores/histórico depois da fundação.

## Reaproveitamento e dependências

| Base atual | Reuso | Limite/trabalho novo |
| --- | --- | --- |
| ProfileStore/CharacterProfile | Identidade e XP central | Aparência/narrativa precisam esquema e migração; multichar exige isolar inventários/capabilities |
| GearData/GearSystem/GearMenu | Equipamento e custos reais | Recompensas usam serviços existentes; não criar segunda raridade ou simplificar stacks |
| AdventureStore/RiftRun/ReturnPoint | Referência para estados/retornos/resgate | Sessão de duelo distinta; flags PvE não viram autorização PvP |
| HubTheme/HubNavigation | Componentes/identidade visual | Dez abas já ocupam espaço; reorganizar navegação em vez de acrescentar indefinidamente |
| Companions | Propriedade/vínculos/recuperação | Regras por atividade; isolamento exige auditar entidades/eventos externos |
| Atlas/núcleos/descobertas | Objetivos de exploração | Eventos narrativos sem revelar estruturas desconhecidas ou buscas pesadas |
| DEVKIT e performance | Produção e medições | Só ferramentas e otimizações justificadas por necessidade observada |

## Ordem recomendada do Alpha — proposta

1. **Fechar o corte atual:** revisão curta de Forja/loot/receitas, Bestiário e interfaces; LAN dos sistemas novos. Corrigir problemas observados sem repetir toda bateria externa. Captura atual bloqueada por falha de foco da ferramenta no XMCL, sem provar falha do jogo; preservar restrição histórica de inputs GLFW até recuperação segura.
2. **Regras de aventura e permissões:** decidir opt-in/migração dos mundos, identidade dos testadores e comportamento LAN. Não aplicar bloqueios durante os testes atuais por surpresa.
3. **Prova cosmética mínima:** validar renderização/animação antes de editor e catálogo. Falha nesse ramo não impede narrativa independente.
4. **Raven e uma missão completa:** mensagem → objetivo real → recompensa única → persistência/reconexão. Depois poucas missões variadas e uma troca fixa validada.
5. **Duelo sem aposta:** consentimento, arena, contagem, resultado, retorno/recuperação; custódia somente depois, com falhas/duplicação/dano externo testados.
6. **Consolidar:** usabilidade, balanceamento, benchmarks direcionados e regressões afetadas; expandir conteúdo para o Beta conforme evidência.

Narrativa não depende do criador pronto; ordem pode mudar por decisão conjunta. Não iniciar todos os ramos simultaneamente. Sugestão criativa: Raven reconhecer a primeira arma evoluída ou Ruptura concluída, usando marcos reais. Recompensas retroativas para saves antigos exigem regra explícita.

## Performance e etapas posteriores

Eventos, snapshots/caches justificados, carregamento sob demanda e sincronização limitada por mudança. Renderização no cliente, decisões no servidor. Não varrer missões/entidades por frame ou carregar universos que só existem narrativamente. Arquitetura extensível não exige framework para toda possibilidade futura.

Preservar mundos exclusivos para benchmarks: **Massacre Carmesim** (Epic Fight/WoM, IA, área, partículas/Kill Shatter) e **Voo Dracônico** (Saint's Dragons, chunks inéditos versus pré-gerados) são destaques; também Cataclismo Arcano, Metrópole Viva e Ruptura Cooperativa. Cenários planejados não são resultados já medidos. Medir FPS/frametime, TPS/MSPT, RAM/VRAM e gargalos pertinentes; indisponíveis = NÃO MEDIDAS. Não executar stress extenso nesta rodada documental.

Beta: conteúdo/campanha, novos contatos/universos, Rupturas/dungeons/vilas, Pesadelo/Malgrath/diretor, bosses/cinemáticas/dublagem, cosméticos/companheiros/arenas/endgame. 1.0: consolidar campanha/progressão e conteúdo inicial/intermediário/final, coop/PvP consensual, arte, compatibilidade e desempenho. Sem prazos artificiais.

## Documentos operacionais

- [Roadmap](ROADMAP.md), [arquitetura](ARCHITECTURE.md), [briefing original](DOCUMENTO_MESTRE.md): preservar histórico; checkpoints recentes distinguem estado atual de propostas antigas.
- [Evolução do Legado](EVOLUCAO_DO_LEGADO_0.10.0.txt), [Bestiário alfa](BESTIARIO_ALFA_0.9.0.txt), [viabilidade dos companheiros](DRAKOMANICO_COMPANIONS_FEASIBILITY.md).
- [Primeira Ruptura](PRIMEIRA_RUPTURA_0.3.0.txt), [Ares](ARES_HUD_INTEGRACAO.txt), [Kill Shatter](KILL_SHATTER_INTEGRACAO.txt), [performance](PERFORMANCE.md).

Entrega desta rodada: visão registrada, classificação técnica e ordem sugerida. Nenhum sistema novo implementado, mod instalado, save alterado ou teste de runtime realizado. Aguardar decisão conjunta para próxima atenção.
