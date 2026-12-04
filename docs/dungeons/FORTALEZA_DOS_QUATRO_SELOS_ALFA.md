# Fortaleza dos Quatro Selos — proposta para o Alpha

29/11/2026 · referência original: Core0.16.0. **Proposta inicial de conteúdo e arquitetura, anterior aos laboratórios implementados.** A visão integral de Drakomanico e Luna está preservada em [VISÃO ORIGINAL](FORTALEZA_DOS_QUATRO_SELOS_VISAO_ORIGINAL.txt). Este corte não substitui os quatro selos nem antecipa a fortaleza monumental.

Estado02/12: [consolidação036](FORTALEZA_CONSOLIDACAO_036.md) implementa seleção Normal/Difícil, encontros registrados, prêmio único e saída no laboratório plano.93JUnit, fluxo nativo e reinício passaram; práticos/LAN pendentes. Instância dimensional completa, região física e proteção do cenário plano continuam separados/pendentes. Os parágrafos de proposta abaixo são históricos.

Atualização30/11: o primeiro laboratório plano foi construído como datapack isolado, com verificações nativas e capturas reais. Estado e limites atuais em [LAB0.1](FORTALEZA_DOS_QUATRO_SELOS_LAB_0.1.md). O restante deste documento preserva a proposta29/11; aprovação para aplicação no modpack continua pendente.

## Corte jogável proposto

Uma entrada, um hall, duas alas exploráveis e uma arena. Um a quatro jogadores, inclusive solo, em uma única expedição ativa. Meta de duração: 15–25 minutos, a validar; não é tempo medido. Na história deste prólogo, **Luz e Peso permanecem intactos**; Correntes e Runas foram danificados. O jogador restaura esses dois para chegar ao santuário. Não exibir quatro puzzles concluídos quando só dois existem.

![Planta conceitual; não é captura do jogo](../../assets/dungeons/fortaleza-dos-quatro-selos/planta-conceitual.png)

Planta preliminar de 96×96 blocos, altura máxima de 24, coordenadas locais. Salas, corredores e arena podem ser construídos separadamente como templates. O bloco inicial de construção será um **blockout funcional**, seguido de acabamento em pedra escura, metal, correntes, carmesim e ouro envelhecido. A arte não substitui portas, colisões ou estados reais.

| Ambiente | Papel no Alpha |
|---|---|
| Entrada/pátio | Apresentar o objetivo, reunir o grupo e oferecer saída segura |
| Hall | Mostrar os quatro selos, os dois íntegros e os dois a restaurar; conectar os caminhos |
| Ala oeste | Encontro finito + puzzle das Correntes + primeiro selo |
| Ala leste | Pistas observáveis + puzzle das Runas + encontro finito + segundo selo |
| Santuário/arena | Confirmação do grupo, chefe provisório e conclusão |

As alas podem ser resolvidas em qualquer ordem; o portão final exige ambas. Evitar salto obrigatório difícil neste primeiro corte. Parkour continua útil na exploração sem ser uma chave obrigatória de progressão.

## Os dois puzzles

**Correntes.** Três alavancas têm correntes de um, dois e três elos visíveis. A inscrição diz: “A menor desperta a seguinte; a mais pesada fecha o pacto.” A sequência é menor → média → maior. Cada acerto altera uma corrente/indicador; erro recoloca somente o mecanismo no início, com feedback claro. Sem dano punitivo e sem novos inimigos infinitos a cada erro. Um jogador resolve sozinho; o grupo compartilha a sequência.

**Runas.** Três símbolos, acompanhados de nomes legíveis, representam Sol, Chama e Olho. A inscrição observável diz: “Sob o Sol, a Chama desperta. O Olho testemunha por último.” O jogador aciona Sol → Chama → Olho. Não depender apenas da cor, de adivinhação ou de conhecimento externo. Pistas ficam acessíveis antes da tentativa. A versão final poderá distribuir inscrições pela ala; o Alpha começa com uma relação clara entre pista, símbolo e controle.

Ambos usam um mesmo mecanismo de **entradas ordenadas**, com apresentações diferentes. Após resolver o puzzle e encerrar o encontro daquela ala, o pedestal permite restaurar o selo. Ações duplicadas das duas mãos, jogadores simultâneos e cliques rápidos precisam ser tratados no servidor. Reabrir uma porta concluída não reinicia o encontro nem concede novamente XP de conclusão.

Luz/espelhos e Peso/cooperação ficam reservados para expansão. Quando forem implementados, Peso deverá ter solução equivalente solo; não depender de pets, itens jogados ou jogadores extras para destravar o caminho obrigatório.

## O que existe e o que precisa ser criado

| Base real inspecionada | Reaproveitamento e limite |
|---|---|
| `adventure/ReturnPoint.java` | Modelo de posição/dimensão/orientação e serialização reutilizável |
| `adventure/RiftAdventure.java` | Referência de entrada, retorno, confirmação de mortes, recuperação e limites. Vários métodos são privados e específicos da arena; não são uma API genérica pronta |
| `adventure/AdventureStore.java`, `RiftRun.java` | Persistência defensiva já existe, mas suporta uma arena, fases WAVE/BOSS e até oito membros; não controla setores, puzzles ou várias dungeons |
| `profile/ProfileStore.claimAdventureReward` | XP e recibo da conclusão no mesmo arquivo, com chave idempotente por jogador/sessão. Histórico limitado a 2048 resgates por personagem; sem descarte automático de recibos |
| `gear/GearSystem`, `GearData`, `GearRules` | Equipamentos elegíveis, XP de armas, raridade e runas. Não criar uma progressão paralela |
| `client/HubTheme`, `RuneIcons`, `TutorialsScreen` | Componentes de interface e ajuda reutilizáveis; ainda não há interface própria de dungeon |
| `atlas/DiscoveryStore`, `WorldNuclei` | Descobertas e classificação podem receber um local real. Não revelam nem geram automaticamente a fortaleza |
| Bestiário e guardas de companheiros | Regras existentes devem ser consultadas; restrições atuais da Carmesim não se aplicam automaticamente à nova atividade |

**Novo desenvolvimento proposto:** definição da dungeon; execução por setores; entradas de puzzle; atuador de portas; registro de encontros/UUIDs; política regional; sincronização de objetivos; recuperação e integração com o Hub/Atlas. Preservar o formato e comportamento da Ruptura Carmesim. Extrair auxiliares pequenos quando houver necessidade concreta, com testes de regressão, em vez de copiar `RiftAdventure` para cada fortaleza.

## Arquitetura mínima reutilizável

- **DungeonDefinition:** dados validados de salas, limites, controles, portas, pistas e encontros. IDs estáveis e posições relativas à origem; tipos de condição/ação permitidos, sem comandos arbitrários vindos do cliente. Os templates `.nbt` cuidam da construção; os dados cuidam das regras.
- **DungeonRun:** UUID, versão da definição fixada na criação, participantes, progresso dos setores, sequência dos puzzles, inimigos registrados e estado da conclusão. Servidor decide transições; cliente recebe somente a apresentação necessária.
- **DungeonStore e retornos:** arquivo próprio de progresso, separado da arena atual e do perfil. Retornos pequenos e recuperáveis ficam independentes do progresso do encontro. Registrar/salvar destino antes de teleportar; uma falha na preparação impede a entrada.
- **MechanismController:** posição registrada → entrada autorizada → estado do puzzle → alteração pontual de porta/luz. A porta muda uma vez por transição; não reconstruir corredores a cada tick. Bloquear a ação nativa quando ela produziria uma segunda ativação do mesmo mecanismo.
- **EncounterController:** encontros finitos e pertencentes à expedição; avanço por mortes confirmadas após o evento, nunca pelo simples desaparecimento de uma entidade. UUID ausente/chunk descarregado não significa vitória.
- **DungeonRegionPolicy:** limitações somente na dimensão/região/expedição correspondente, com entrada e saída explícitas. Nada de desligar parkour, magia, montarias ou construção globalmente.

Estado de setor: bloqueado → disponível → em exploração → objetivos pendentes → selo restaurado/concluído. Puzzle e combate têm estados independentes: derrotar inimigos não resolve a sequência, nem resolver a sequência apaga inimigos vivos. A arena só pode iniciar quando os dois selos danificados estiverem restaurados e os outros dois íntegros.

O arquivo [alpha-layout.draft.json](../../assets/dungeons/fortaleza-dos-quatro-selos/alpha-layout.draft.json) é um **rascunho de autoria**, fora dos recursos do Core. Não existe carregador para ele nesta entrega; o codec de runtime será definido ao implementar o primeiro mecanismo.

## Chefe provisório e recompensas

**Candidato: `mowziesmobs:ferrous_wroughtnaut`, do Mowzie's Mobs já instalado (`mowziesmobs-1.8.2.jar`).** O ID aparece nos recursos/loot/idioma do artefato local. É um candidato para a figura de guardião blindado; ativação, colisões, padrões, vulnerabilidade, dano de Epic Fight/magias e funcionamento dentro da arena ainda precisam de teste. Não anunciar sua compatibilidade como concluída nem tratá-lo como o boss autoral já pronto.

No Alpha, a apresentação pode ser “Avatar provisório do Vigia”, identificando o mob-base. Preservar seu modelo, animações, lógica e autoria. Correntes gigantes, aprisionamento, fases e golpes próprios pertencem à evolução do **Vigia das Correntes**. Um mob vanilla poderá servir como fixture técnica enquanto se testa o controlador, sem ser apresentado como a entrega artística do chefe.

Classificação provisória: **Núcleo IV**, coerente com a classificação atual de Mowzie's; não é dificuldade medida nem bloqueio de nível aprovado. Só fixar nível, dano e escala por grupo após testar o encontro. Não multiplicar vida e dano automaticamente por quatro no cooperativo.

Proposta de recompensa inicial: **80 XP de conclusão por participante elegível**, valor para balancear, usando a XP central. Usar uma chave estável de instância/conclusão, resgate pendente e limite do perfil. Participação e elegibilidade ficam registradas pelo servidor; entrar depois da vitória não habilita prêmio. Loot nativo do chefe segue suas regras e os sistemas existentes de equipamentos, sem conceder uma segunda cópia por nosso botão.

Itens personalizados de recompensa individual exigem tratamento próprio de bolsa cheia, NBT completo e reinício entre entrega e recibo. O recibo de XP existente **não prova atomicidade de uma entrega de itens em outro arquivo**. Começar com XP funcional e loot nativo; acrescentar relíquia/material autoral após validar esse fluxo, sem entregar itens por clicar repetidamente na saída.

## Proteção e mobilidade

Paredes/portas só são protegidas dentro da região cadastrada. Permitir apenas os mecanismos e elementos destrutíveis explicitamente marcados. Validar quebra, colocação, baldes/fluidos, explosões, pistões, fogo e ações de entidades; limpar blocos de uma explosão sozinho não cobre todos esses caminhos.

Bloquear travessia de setores ainda fechados e entrada/saída por teleporte não autorizado. Preservar o último ponto válido e uma rota de retorno segura; checar fronteiras apenas de participantes e em intervalo limitado. Validar permissões de setor também na ativação de selos e do chefe, para que atravessar uma parede não resolva o objetivo. Eventos comuns de teleporte não interceptam necessariamente toda magia/mod; é indispensável uma matriz real de compatibilidade.

No primeiro corte, montarias e invocação de companheiros ficam impedidas na região do desafio, com aviso antes da entrada e **sem descartar entidades ou vínculos**. Entrar desmontado; invocados devem ser recolhidos por caminhos oficiais antes do transporte, ou a entrada é recusada com explicação. Pets não podem resolver placas ou acionar encontros indevidamente. Fora da região, preservar todas as funcionalidades.

Não trocar silenciosamente o modo de jogo, `keepInventory` ou regras de outros mundos. Morte, drops e retorno precisam de um contrato claro e testes; o protótipo deve informar que usa as regras normais de morte do mundo antes da entrada. Criativo administrativo é teste, não participante elegível a prêmio.

## Solo, cooperação e recuperação

Uma expedição de um a quatro jogadores. Grupo confirmado antes do primeiro encontro; novas entradas tardias exigem regra explícita, não participação automática. Sequências e portas são compartilhadas. Desconexão não apaga o progresso nem concede vitória. O retorno pendente sobrevive à saída/reinício e deve continuar acessível mesmo se o estado de combate estiver bloqueado por dados inválidos.

Após reiniciar, recuperar a definição, selos e UUIDs. Distinguir inimigo descarregado, morto e perdido. Se não for possível recuperar um encontro, interrompê-lo com retorno disponível, sem presumir conclusão ou pagar prêmio. No primeiro laboratório, reset somente administrativo, com região vazia e nova identidade de execução; repetição automática/instâncias concorrentes ficam para depois. Reconciliar inimigos/drops antes de permitir um novo teste.

## Performance e ferramentas

Eventos para controles, mortes e mudanças de sessão; atualização de objetivos só quando mudarem. Checagens periódicas limitadas a membros e encontros ativos; nada de procurar todas as entidades/estruturas do mundo a cada tick. Limite inicial proposto: até quatro inimigos por encontro e oito vivos por expedição; chefe único, sem ondas infinitas. Valores ainda precisam de teste.

Não manter setores vazios simulando encontros. Não forçar todos os chunks da planta; tickets temporários só quando necessários e sempre liberados. **Desativar a lógica de uma sala não garante descarregar seus chunks:** distância, jogadores e tickets do Minecraft continuam determinando isso. Sem promessa de ganho de FPS nesta análise.

Reaproveitar Python/Pillow para planta, validação de coordenadas e assets modulares; templates de estrutura para as salas; biblioteca visual do Core para objetivos/ajuda. Blockbench pode servir a peças representativas depois da validação de seu formato/renderer. O DEVKIT confirma download do Blockbench, não uma pipeline artística já homologada. Não é necessário instalar novos mods, Blender ou editores para iniciar o blockout.

## Ordem de implementação e aceite

1. **Blockout em mundo exclusivo:** salas/corredores, entradas legíveis, circulação de quatro jogadores, saída e região cadastrada. Sem geração automática no Overworld nem alterações de saves pessoais.
2. **Fatia vertical das Correntes:** uma sequência, uma porta, um encontro finito, um selo e persistência. Testar erro, clique duplicado, interação simultânea, saída e reinício.
3. **Segunda ala reutilizando o mecanismo:** Runas, pistas e duas condições independentes para liberar o portão final.
4. **Chefe e recompensa:** testar candidato, retorno, morte, desconexão, XP única e loot. Validar armas/magias/pets permitidos e distinguir conclusão legítima de morte cancelada/admin/entidade perdida.
5. **Integração e acabamento:** Atlas com local realmente descoberto, objetivos e ajuda no Hub, texturas/iluminação/efeitos e capturas reais. Depois do laboratório, proposta de acesso por portal a uma dimensão dedicada estática, uma expedição por vez; não construir sistema de infinitas dimensões agora.

Aceite mínimo: concluir solo e com dois clientes LAN; retomar após salvar/reiniciar com um selo aberto; não travar por morte/desconexão; não duplicar prêmio; impedir atalhos de quebra/teleporte nos casos auditados; confirmar que ações fora da região permanecem normais; encerrar sem entidades/tickets órfãos. Testar GUI e dungeon visualmente, não apenas compilar. Escalar para quatro jogadores e medir custo com a fortaleza ativa/inativa antes de anunciar performance ou cooperação de quatro como homologadas.

## Estado desta entrega

Visão original arquivada, fontes inspecionadas, arquitetura e layout propostos, rascunho de autoria e planta conceitual produzidos. A validação do rascunho verifica referências, limites e caminho de progressão; **não executa Minecraft nem testa a dungeon**. Core0.16.0, mods, saves, controles e configurações de geração permanecem como estavam. A construção jogável é o próximo bloco.
