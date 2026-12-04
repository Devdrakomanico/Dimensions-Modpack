## Refinamento visual aplicado —29/11/2026

Core0.14.0 nos três laboratórios. [Entrega e evidências](REFINAMENTO_VISUAL_0.14.0.md). Primeiro corte: navegação em cinco grupos, estados de botões, material de painéis, selo animado, equipamento inicial, contexto de atributos, Forja e receitas, rodapé legível. 72JUnit/121classes não-cliente preservadas; capturas reais parciais em duas resoluções. Seguem pendentes reflow completo, Curios/slots, constelação, seletor de mods e estados/custos completos. Parkour permanece adiado pelo usuário.

## Prioridade visual — 29/11/2026

[Revisão de interfaces](REVISAO_VISUAL_E_USABILIDADE_2026-11-29.md) concluída como diagnóstico: 38 pontos, primeiro layout/leitura/navegação; depois componentes e informação; ações de catálogo/Forja/Bestiário; por fim animações. Melhorias propostas ainda não aplicadas. Parkour restante adiado para teste manual pelo usuário; não interromper esta prioridade para repetir ensaios anteriores.

# Direção atual: etapa autoral A autorizada em 24/11/2026

Visão de longo prazo registrada em 28/11/2026: [DRAKOMANICO_MASTER_VISION.md](DRAKOMANICO_MASTER_VISION.md). Contém classificação do estado real, dependências e sequência proposta do Alpha. Não autoriza iniciar novas implementações; preservar corte Core0.10.0 e decidir a próxima atenção com o usuário. Pesadelo/Malgrath/campanha ampla/dungeons/vilas são expansão Beta, sem instalações ou mudanças de saves nesta rodada.

Core0.7.0 —27/11: núcleos/rotas/descoberta configurados e instalados conforme autorização para alfa;29testes curtos/auditoria, sem exploração extensa. Guia NUCLEOS_RUNTIME_0.7.0.txt. A separação é de progressão e Atlas, mantendo geração física nativa; regiões exclusivas/estradas não implementadas. Descoberta privada loaded-only e filtros de núcleo adicionados. Validar com jogadores antes de homologar balanceamento/MP, conforme pedido.

27/11 — núcleos de exploração: primeiro corte preparado em NUCLEOS_DO_MUNDO.txt. Itinerários de mapa escolhidos após usuário delegar viabilidade;137 definições/2pontos autorais classificados em5núcleos,139ligações lógicas. Tags candidatas não instaladas; nenhuma alteração de geração/saves. Próximo: registro vivo e ensaio de distribuição de dois núcleos em mundo novo, respeitando placements nativos. Core0.6.0/77JARs mantidos.

O usuário autorizou iniciar nossos mods. Implementar Core e RPG inicial como protótipos isolados, preservando as pendências de compatibilidade e LAN do conjunto externo. Detalhes e limites no checkpoint autoral ao final.

# Roadmap e decisões
## Acervo e consolidação externa — histórico de 24/11/2026

O usuário confirmou o roteiro: obter os mods nomeados no prompt consolidado, verificar o que funciona, investigar correções e só então seguir para os sistemas próprios. Isso substitui a antiga retomada que levava diretamente da base mínima à primeira Ruptura. LAN permanece prioritária; dedicado não bloqueia a pesquisa/instalação experimental atual.

- Catálogo original: 62 itens nomeados. Obtidos 60; Souls-like Universe original e Warriors of World original continuam sem fonte/identidade oficial suficiente. Variantes foram catalogadas separadamente.
- Acervo: 99 arquivos incluindo bibliotecas, alternativas e versões para comparação; 23 com SHA-512 publicado conferido, demais com integridade de arquivo/tamanho e SHA-256 local. Não é uma pasta de mods para carregar inteira.
- Patches Infernal, Sanji e WoW2 recuperados no CDN oficial. Sanji Fork também obtido como alternativa, sem coexistir com original.
- Forge 47.4.28 + Epic Fight 20.14.17 preparados em linha separada; versões escolhidas pelos requisitos dos arquivos, sem alterar o legado.
- Instância `Drakomanico DEV - Moderno`: núcleo apenas Epic Fight iniciou, criou `DRAKO-MODERN-01-CORE`, salvou e reabriu. Não é aprovação de combate ou LAN modernos.
- Backup anterior aos addons criado. Etapa 01 abriu mundo e Sanji Fork causou dano básico. Etapa 02 Battle Arts falhou por classe ausente e foi separada. Etapa 03 abriu mundo e Wukong causou dano básico; avisos pendentes. Etapa 04 com otimizações abriu menu/mundo e preservou o alvo após reiniciar; benchmark e LAN pendentes. Etapas e escopo em `config/modern-lab.candidate.json`.

Próximos marcos: testar grupos de armas/estilos; comparar variantes de criaturas, chefes e magia com suas dependências; auditar armas/entidades e controles; medir desempenho e completar LAN; somente então considerar uma base recuperável aprovada e os módulos autorais. Não começar RPG, interfaces finais ou Rupturas enquanto o conjunto externo estiver em consolidação.

## B0 — Organização e diagnóstico

- [x] Preservar o briefing original nesta pasta.
- [x] Registrar o caminho do XMCL informado pelo usuário.
- [x] Inspecionar os metadados da instância 1.20.1 e a pasta de mods.
- [x] Verificar execução do JDK 17 e disponibilidade do Git.
- [x] Preparar arquitetura, matriz inicial e critérios de teste.
- [x] Validar o runtime com lançamento real do jogo (execução registrada em B2).

B0 é uma base de trabalho documental e de diagnóstico, não uma instalação jogável.

## B1 — Fechar a combinação de combate

Identificar os projetos oficiais de Epic Sanji, Wukong e Warriors of World sem confundir forks. Examinar arquivos específicos de Infernal Gainer e Weapons of Miracles para obter requisitos exatos do Epic Fight. Comparar uma linha antiga de maior cobertura com uma linha mais recente; decidir explicitamente os addons que ficam de fora. Registrar URLs de arquivos, versões, dependências, licença e SHA-256 dos downloads autorizados.

Saída: conjunto concreto de dependências para instalação; nenhuma linha pode ser chamada de compatível apenas por listar Minecraft 1.20.1.

### Avanço de B1 — 23/11/2026

- Identificados Epic Sanji original, Wukong original, port Wukong Compact e Warriors of World 2. A identidade da versão original de Warriors of World continua pendente; não foi substituída silenciosamente por WoW2.
- Confirmado no changelog: Infernal Gainer 20.1.8 recomenda Epic Fight 20.6.5; essa versão de Epic Fight recomenda Forge 47.2.20.
- Definido primeiro laboratório: Minecraft 1.20.1, Java 17, Forge 47.2.20 e Epic Fight 20.6.5, acrescentando Infernal Gainer somente depois do teste do núcleo.
- Comparadas linhas legada, intermediária e recente na matriz. A versão final do pack continua aberta.
- Preparada lista exata em `config/combat-lab.candidate.json`. É uma candidata documental, não um lock de arquivos verificados.
- Pendente antes da instalação: baixar de fontes oficiais no escopo autorizado, verificar hashes e ler os metadados internos dos JARs para confirmar dependências transitivas. Se surgirem requisitos adicionais, atualizar a candidata antes de instalar.
- Nenhum download, instalação ou teste de gameplay realizado nesta etapa. B1 completo e B2 ainda não aprovados como concluídos.

## B2 — Base jogável isolada

### Preparação realizada — 23/11/2026

- Usuário autorizou prosseguir com a etapa de obter/conferir os arquivos. Foram baixados Forge 47.2.20, Epic Fight 20.6.5 e Infernal Gainer 20.1.8 de fontes oficiais.
- Conferidos SHA-1 publicado do Forge e SHA-512 publicado do Epic Fight; fixados SHA-256 dos três arquivos em `config/combat-lab.artifacts.json`. Para Infernal Gainer, o SHA-256 é referência local, sem hash independente do publicador obtido.
- Examinados `mods.toml`, manifesto e presença de metadados Jar-in-Jar. Divergências do Infernal Gainer registradas em `ARTIFACT_REVIEW.md`.
- Executado instalador oficial do Forge com JDK 17 e destino exclusivo `local/forge-client`; saída 0 e mensagem de sucesso. Perfil gerado: `1.20.1-forge-47.2.20`, herdando `1.20.1`.
- Cópias locais do JSON e JAR vanilla foram usadas para o preparo; arquivos da instância original não foram alterados. Nenhum mod foi ativado.
- XMCL foi aberto para tentar criar a instância pela interface. A automação não conseguiu editar o formulário de forma confiável; formulário fechado sem criação. Não há instância Drakomanico registrada ainda.
- Verificador de artefatos executado com sucesso para os três arquivos. Jogo, servidor e multiplayer não executados.

Próxima entrega pequena: registrar/importar o preparo isolado no XMCL, conferir bibliotecas vanilla/assets e Java selecionado; abrir Forge sozinho e validar menu/mundo descartável. Depois ativar Epic Fight e, em seguida, Infernal Gainer, com testes separados. B2 permanece incompleto.

### Execução do bloco seguinte — 23/11/2026

- Registro da instância concluído e reconhecido visualmente no XMCL: `Drakomanico DEV - Legado`. Script `Register-XmclLab.ps1` verifica hashes, exige launcher fechado, recusa substituir arquivos diferentes e cria apenas a nova instância.
- Forge puro iniciado pelo XMCL com Java 17.0.13. Menu principal observado. Mundo `DRAKO-LAB-01-FORGE` criado, salvo e reaberto com sucesso; saída e encerramento do cliente confirmados.
- Backup do mundo antes do mod: `backups/before-epicfight-20261123-213622`.
- Ativado apenas Epic Fight 20.6.5. Versão confirmada na tela Mods; menu e entrada no mundo observados. Combate, habilidades e compatibilidade multiplayer ainda não aprovados.
- Servidor dedicado Forge instalado em `local/forge-server`, código de saída 0. Ainda não iniciado; EULA não aceita automaticamente.
- Resultados e limites detalhados em `B2_TEST_RESULTS.md`. Infernal Gainer permanece fora da pasta ativa.

**Retomada:** terminar a validação funcional do Epic Fight (arma, modo, ataques e habilidade), depois testar Infernal Gainer com novo backup. Em seguida, iniciar servidor dedicado após resolver a EULA com o responsável e testar conexão cliente/servidor. Não iniciar sistemas de perfis/Rupturas nem adicionar todos os addons antes dessa base. B2 continua parcial.

Criar instância Drakomanico DEV no XMCL. Instalar a combinação autorizada; testar Forge sozinho, Epic Fight e depois um addon por vez. Criar servidor dedicado de testes e registrar cliente/servidor, erros e versões. Somente depois gerar o projeto Java com o MDK correspondente.

Saída: cliente e servidor iniciam e permitem uma sessão real com combate básico; build do mod próprio reproduzível.

## B3 — Perfis e primeira Ruptura

**Retomada mais recente de B2 — 24/11/2026:** dois clientes reais (`Drakomanico` e `DrakoLabGuest`) conectaram por LAN no mesmo PC; `/list` confirmou ambos. Corrigido o datapack de diagnóstico para não depender do registro inicial de habilidades. Medição Sanji LAN ficou em 200 HP após o primeiro ataque; combate continua pendente. Saída do convidado e salvamento normal do host confirmados em log. Reabertura, reconexão e restauração dos equipamentos ainda precisam de execução. O XMCL reaberto mostrou somente o nome do convidado; recuperar/selecionar o perfil do host para repetir a rodada. Dedicado continua desligado e autenticado. B2 parcial; consultar os resultados antes de começar B3.
### Atualização anterior à B3: bloco ampliado de B2

23/11/2026: usuário autorizou pesquisa além da lista inicial e otimizações selecionadas; aceitou a EULA e autorizou o dedicado local. Não reabrir essa autorização como se estivesse pendente.

- Pesquisa ampliada em busca web e índices de vídeos do YouTube, com verificação nas fontes dos autores. `MOD_CATALOG.md` separa candidatos da linha legada, futura linha moderna e exclusões por multiplayer. Não houve visualização integral dos vídeos.
- Arena `DRAKO-LAB-02-COMBAT` criada com comandos e datapack próprio de diagnóstico, limitado aos mundos de teste. Espada: 200 → 193,112 HP. Infernal: 200 → 194,096 HP em singleplayer.
- Infernal 20.1.8 falhou no dedicado por carregar classe de cliente `RenderItemBase`. Retirado dos dois lados e preservado em `local/quarantine`, sem patch no binário.
- Combinação ativa: Epic Fight 20.6.5, Sanji 20.1.6.1, Impactful 20.6.4, ModernFix 5.28.0, FerriteCore 6.0.1 e spark 1.10.53; cliente acrescenta Embeddium 0.3.31. Manifesto de sete arquivos cliente/seis servidor em `config/lab-pack.json`, hashes conferidos.
- Dedicado iniciou, respondeu a comandos e foi salvo/encerrado normalmente. Restrito a 127.0.0.1, autenticação padrão mantida. Correção de ambiente Java via propriedade de sockets documentada em `PERFORMANCE.md` e `Run-LabServer.ps1`.
- spark local: amostra curta ociosa de 20 TPS. Não é benchmark, teste entre PCs ou capacidade certificada.
- Cliente abriu menu com a combinação; ao abrir Multiplayer surgiu aviso do Firewall do Windows. Solicitado ao usuário cancelar manualmente. A automação não alterou Firewall. Conexão real do cliente ainda não executada; servidor deixado desligado após salvamento.

**Próximo bloco:** após o usuário fechar o aviso, iniciar servidor com console interativo e tentar conexão direta. Registrar autenticação e handshake; testar espada/Sanji na arena do dedicado, saída/reentrada e reinício. Depois repetir com dois clientes reais. Ainda não começar perfis, Rupturas ou menus finais. Para ampliar conteúdo, comparar uma segunda combinação moderna sem atualizar silenciosamente este laboratório legado.

Implementar personagem, dados versionados, uma dimensão de teste e retorno. Executar o cenário completo do documento mestre e os testes de falha. Não expandir o catálogo antes de comprovar preservação de inventário e base.

## Depois

Progressão e loot; masmorra solo/cooperativa; novas Rupturas; NPCs e social; apresentação. Diagnóstico de desempenho e servidor dedicado acompanham cada entrega.

## Decisões pendentes

| Decisão | Proposta inicial | Evidência necessária |
| --- | --- | --- |
| Versão base | Minecraft 1.20.1 + Forge | Melhor cobertura viável dos addons prioritários |
| Versões exatas de combate | Não fixadas | Dependências dos arquivos e testes |
| Mod próprio | Um projeto, módulos internos | MDK e APIs da combinação escolhida |
| Primeira Ruptura | Dimensão previamente definida | Retorno e persistência reproduzíveis |
| Banco/formato persistente | Não definido | Regras de sessão e recuperação; dados dos mods |
| Regra de morte | Não definida | Decisão de design antes de recompensas persistentes |
| Regras de exportação de loot | Não definidas | Itens permitidos, vínculo e recuperação |
| RAM e efeitos padrão | Não definidos | Medição no hardware de referência |

## Registro de autorização

23/11/2026: usuário autorizou montar a base para o mod. Nenhum download ou instalação foi realizado nesta etapa. A restrição do documento mestre sobre instalar dependências continua aplicável.


## Checkpoint ativo ao concluir esta rodada — 24/11/2026

Instância experimental Moderno: etapa 04 com 14 JARs (18 mods reconhecidos pelo Forge, incluindo Minecraft/Forge e conteúdo embarcado). Menu e reentrada no mundo observados. Alvo persistiu com exatamente 192.89217 HP após reiniciar o cliente e acrescentar otimizações. Sem benchmark comparativo e sem LAN moderna. Etapa 02 permanece reprovada na combinação exata; backups e acervo preservados. Base legado e saves pessoais preservados.

Próxima sequência autorizada: continuar módulos externos em lotes com backups — Nightfall/Resurrection, criaturas/chefes, magia e bridges/alternativas separados. Battle Arts exige investigar versões/edição ExCap antes de voltar ao ativo; Ascended Arts merece teste isolado. Não iniciar módulos RPG autorais ainda. Cumprir testes funcionais e LAN antes de aprovar modpack. Contagem corrente: 99 arquivos de acervo, 60 de 62 nomes originais; bibliotecas e variantes não equivalem a 99 mods simultâneos.


## Testes de combate e visual — checkpoint de 24/11/2026, noite

- Ativo: etapa 06, 21 JARs (Forge reconheceu 29 mods com conteúdo embarcado e base). 102 arquivos no acervo, 26 com SHA-512 publicado conferido; 60/62 nomes originais obtidos. Não carregar os 102 juntos.
- Nightfall 3.4.2: menu/mundo e Vanguard Sword efn:sword_of_pioneer com dano básico observado, alvo 200 → 193.0896 HP após um clique.
- Resurrection com patch: cdmoveset:katana equipada, primeira tentativa 200 HP; segunda após movimento de aproximação 188.1344 HP. Não concluir hitbox ou alcance exato sem medir posição e repetir.
- Ascended Arts, isolado de Battle Arts: carregou e permitiu entrar no mundo junto deste lote. Habilidades próprias ainda não testadas; não herda a reprovação de Battle Arts.
- Advertências: Nightfall recomenda AAA Particles, não instalado nesta rodada (opcional nos metadados). Há erros de leitura de animações sem construtor em recursos de Nightfall, Sword Soaring e WoM; coletados no relatório local, não resolvidos. Os golpes acima não aprovam todas as armas/animações.
- Mundo descartável salvo e retorno ao menu observado. Outro save chamado New World foi encontrado e preservado; não abrir para estes testes. Só usar DRAKO-MODERN-01-CORE.
- Artes provisórias v1: thumb aplicada ao perfil XMCL; menu inicial personalizado observado. Variante adicional sem texto/hero, drakomanico-menus-v1.png, preparada para listas e configurações para evitar sobreposição do logo aos nomes dos mundos. Todas as artes e prompts estão em assets/branding/v1, geradas por image_gen integrado.
- Etapa seguinte: validar especiais/combos e os avisos; continuar criaturas, chefes, magia e variantes em lotes separados. LAN moderna e benchmark comparativo seguem pendentes. Legado e autenticação do dedicado preservados; Battle Arts permanece fora do ativo.

## Autorização autoral corrente — 24/11/2026

O usuário pediu explicitamente prosseguir com o roteiro e a criação dos nossos mods. Isso autoriza iniciar a etapa autoral A (núcleo compartilhado) e o protótipo B de progressão, mesmo com a validação externa ainda incompleta; as pendências externas continuam abertas. Um JAR modular Drakomanico Core 0.1.0, Java 17, Forge 47.4.28, fonte em mods/drakomanico-core. Não criar vários JARs apenas por organização.

Escopo inicial: personagem protótipo por conta, UUID do personagem separado, nome, XP e nível configurável, com dados controlados pelo servidor e esquema versionado no save. Não é persistência entre saves/servidores, seletor de vários personagens, transferência de inventário, Rupturas, progressão automática por mortes, balanceamento de armas ou solução do Battle Arts. A XP de teste exige permissão administrativa. Inventários e atributos externos não são copiados ou modificados.

Build-DrakomanicoCore.ps1 usa MDK oficial com hash fixado em config/authoring-mdk.json, Gradle 8.8 com checksum e ForgeGradle 6.0.54. Caches em local/gradle-cache. JDK 17 precisa de jdk.net.unixdomain.tmpdir apontando para local/sockets neste ambiente para evitar falha AF_UNIX de loopback. Não alterar configurações globais do Windows por isso. O wrapper JAR do MDK é restaurável pelo script e não deve ser versionado.

Add/Restore-ModernLabStage aceitam também artefatos autorais de config/authorial-mods.artifacts.json por hash, com sourcePath restrito ao workspace. Preservar backups e saves. A compilação e execução precisam ser verificadas antes de afirmar entrega jogável.

Checkpoint autoral concluído: Core 0.1.0 compilado, seis testes JUnit aprovados. Personagem Drako Laboratório manteve UUID b6e1300d-8893-4bd5-bf3c-a8ee85d0ec67, nível 3 e 250 XP após fechar/reabrir completamente o cliente. Apenas singleplayer validado; LAN e dedicado com nosso JAR pendentes. Próximas etapas: validar dois jogadores/autoridade, definir atributos/raridades, ampliar RPG sem alterar automaticamente armas externas. Referências visuais novas em assets/branding/references/user-2026-11-24/DIRECAO.txt. Não afirmar que a skin/arte v1 já incorporou essas referências.


## Rodada de validação da base — 25/11/2026

Moderno permanece com 23 JARs, sem novos mods nesta rodada. Arena DRAKO-MODERN-01-CORE; New World preservado. GIF novo do Drako observado em movimento na pausa, sem cobrir botões; selo do carregamento já observado. Intro configurada, mas ainda sem inspeção durante seu ciclo curto.

Ascended Arts 0.3, arma ascended_arts:skysplitter_jian: alvo NoAI de 200 HP caiu a 190.112 após primeiro golpe. Quatro ataques separados, com reposicionamento relativo a 1,75 bloco após o avanço da arma, resultaram em 160.448 HP. Carga inata observada em 0/28/56/84/cheia. Isso não é um combo contínuo validado. Atalho inato separado temporariamente em F8, pois X conflitou com Wukong; apenas o atalho alterado foi restaurado ao botão esquerdo depois de fechar o cliente, com backup anterior preservado.

Especial em F8: animação executada e carga consumida; HP antes/depois 160.448, sem dano observado. Avanço levou personagem para fora da plataforma 17x17, até a água. Retornado à arena por teleporte sem reiniciar alvo. Repetir em arena maior e verificar sequência/lock-on antes de atribuir falha ao mod. Não declarar especial aprovado, arma toda reprovada ou todos os avisos resolvidos.

Core consultado diretamente: Drako Laboratório, nível 3, 250 XP, personagem b6e1300d-8893-4bd5-bf3c-a8ee85d0ec67 preservados. Sessão mostra nome DrakoLabGuest, porém /data get entity @s UUID retornou exatamente o owner do NBT salvo: [2020899769,-682871791,-1864775429,-1308270040]. Portanto é a mesma identidade efetiva; não certificar dois perfis separados pelo nome da tela. Próximo teste de isolamento exige UUIDs diferentes. Não alterar o Core para identificar por nome nem alterar contas/autenticação automaticamente.

Função audit_ascended adicionada ao datapack somente da arena e fonte em testpacks/modern-functions. Mundo salvo normalmente, todas as dimensões salvas, cliente encerrado. Relatório: reports/modern-08-ascended-audit-20261125.local.json; evidências filtradas no arquivo correspondente. LAN moderna, especiais/combos dos demais addons e expansão SLU continuam pendentes. Próximo passo: ampliar arena descartável para repetição do especial, mantendo essa combinação antes de instalar outro lote.

## Repetição concentrada — especial Skysplitter — 25/11/2026

Criada arena 65x65 no mundo descartável, com backup integral anterior em backups/wide-skill-20261125-124519. Alvo NoAI com resistência a knockback 1; preparação pediu 2000 HP, mas leitura real foi 1024 (limite observado). Fonte e função da arena corrigidas para pedir 1024 nas próximas rodadas. Observador audit_watch somente lê HP a cada 5 ticks e informa mudanças; não move entidades, causa dano ou concede carga. audit_stop cancelou agendamento e removeu objetivo temporário antes do salvamento.

Seleção explícita em G: marcador e acompanhamento da câmera observados. Especial em criativo: 1024 → 1023 → 1014.1008 → 1005.20166 → 996.3025 HP. Retornado a sobrevivência; tentativa antes da carga não executou. Quatro golpes normais carregaram o especial (25/50/76/cheia) e deixaram alvo em 960.7058. F8 então executou especial e consumiu carga: 959.7058 → 950.80664 → 941.9075 → 933.0083 HP. Dano multigolpe do especial confirmado também em sobrevivência; não é combo contínuo ou validação de todas as armas.

Resultado supera a pendência de dano da Skysplitter daquela tentativa anterior. Seleção de alvo é uma explicação plausível para o avanço sem acerto, mas arena, distância e resistência a knockback também mudaram; não declarar causalidade isolada ou patch de mod. Nenhum JAR alterado/adicionado. Mundo salvo, cliente fechado, atalho temporário F8 restaurado ao botão esquerdo. Evidências e valores em reports/ascended-wide-20261125.local.json e arquivo evidence correspondente. Próximo foco: especiais de Nightfall/Resurrection/Wukong em rodadas curtas e depois LAN com UUIDs distintos; SLU permanece para lote posterior.

## Especiais em lote — Nightfall, Resurrection, Wukong — 25/11/2026

Mesmos 23 JARs; arena descartável 65x65, alvo NoAI 1024 HP e resistência a knockback 1. Backup integral em backups/addon-specials-20261125-130309. Ensaios de ativação/dano em criativo, não testes de carga/consumo em sobrevivência. Fontes audit_nightfall/audit_resurrection/audit_wukong em testpacks/modern-functions; reaproveitam audit_wide e audit_watch.

Nightfall Vanguard Sword: F8 não confirmou animação/execução nem alteração de HP (1024 → 1024); pendente, sem reprovar arma ou insistir nesta rodada. Resurrection katana: F8 causou 1024 → 1012.1632 HP. Wukong Jingubang: golpe leve 1024 → 1015.1152; F8 posterior causou 1015.1152 → 992.0147 HP e animação observada. Há aproximadamente 11 segundos entre os registros de dano leve e inato; não chamar essa sequência de combo contínuo, Resolute Strike ou cadeia completa validada. Seleção/marker de alvo observados. Dano confirmado apenas para essas ações nas condições descritas.

audit_stop cancelou observador e restaurou sobrevivência; mundo salvo, cliente fechado e atalho F8 restaurado ao botão esquerdo. Evidências filtradas em reports/addon-specials-20261125-evidence.local.txt e relatório JSON correspondente. Sem instalação de novos mods. Pendências: entrada/condição do especial Nightfall; carga e especiais Resurrection/Wukong em sobrevivência; demais armas/combos; LAN moderna com UUIDs distintos. Não reabrir toda a investigação já medida sem motivo novo.

## Prioridade substituída pelo usuário — integração técnica — 25/11/2026

O usuário determinou priorizar mods trabalhando juntos e valores de arquivos/registros, deixando testes reais de combate/jogabilidade para sessões com jogadores. Isso substitui os próximos passos históricos de repetir especiais/combos manualmente. Não retomar esse ciclo como bloqueio de expansão ou da criação autoral. Smoke tests técnicos de inicialização, registros, salvamento e separação cliente/servidor continuam necessários quando a combinação mudar.

Auditoria reproduzível em scripts/Audit-ModIntegration.ps1: 23 JARs ativos com hashes conferidos, 78 dependências explícitas (65 obrigatórias) verificadas por faixas Maven, zero problemas obrigatórios ou IDs duplicados de nível principal. Alternativas embarcadas resolvidas a partir da seleção do último debug.log, sem nova execução. 3.476 declarações JSON no acervo, 393 de arquivos ativos; não equivalem a dano final nem extraem construtores Java. Zero sobreposições nos caminhos de classes principais/recursos examinados não certifica todos os mixins ou registros de código.

Metadados aprovados; recursos pendentes: Avalon merlin_gg.json vazio e 77 animações sem construtor no último carregamento (efn70/cdmoveset5/sword_soaring1/wom1). EFMCompat inativo tem um JSON inválido. Não declarar compatibilidade total, dedicado aprovado ou apagar recursos para esconder erros. Resumo e sequência técnica em docs/INTEGRACAO_TECNICA.txt; baseline com hashes em config/integration-baseline.json; relatórios detalhados em reports/integration-audit.local.json e reports/declared-weapon-skill-catalog.local.json. Próximas ações úteis: corrigir/migrar recursos, exportar atributos do registro carregado e expandir lotes por integração técnica; criação autoral já autorizada e deve preservar valores externos e autoridade do servidor.


## Checkpoint atual — integração técnica, etapa 09 — 25/11/2026

Substitui as pendências históricas de diagnóstico: Core 0.1.1 instalado, seis testes passaram; menu/mundo/exportação/salvamento e encerramento observados. 23 JARs com hashes conferidos, sem dependências obrigatórias pendentes. Exportados 1.524 itens, 31 atributos e 1.861 animações (1.844 resolvidas, 13 compostas sem clipe direto, quatro recursos Nightfall ausentes). Perfil NBT idêntico ao backup por SHA-256.

Compat 1 corrigiu skin vazia/placeholder EMPTY do Avalon e timestamp de Wukong dodge_b1, sem editar JARs. Os 77 avisos de construtor são candidatos extras não correspondentes aos registros/clipes diretos consultados, não 77 habilidades comprovadamente quebradas. Não suprimir mensagens. Quatro ausências reais do Nightfall permanecem em docs/INTEGRACAO_TECNICA.txt; aprovação integral de recursos continua falsa.

Prioridade do usuário: integração e criação autoral, gameplay com jogadores depois. Próximos lotes SLU/criaturas/magia por dependências e smoke tests, sem repetir ataques por arma. Diagnóstico completo é administrativo e síncrono (~28 s após reload), para uso pontual no laboratório. LAN moderna e dedicado não aprovados. Overrides derivados ficam locais sem redistribuição. Evidências: reports/core-0.1.1.local.json e reports/loaded-registry.local.json; baseline em config/integration-baseline.json.


## Entrega SLU — etapa 11 — 25/11/2026

Instalado slu-updated, arquivo enviado pelo usuário slu_9990.3.1.20.1-remade.jar, SHA-256 1fdc8ff5816fd07d2021ab36ae4190ef27aff75efc3cb3c00317d3e9f423470b; versão interna declarada 9982.3.1.20.1. Não instalar simultaneamente slu-rework (mesmo modId). Moderno agora tem 25 JARs: hashes e dependências obrigatórias passaram, sem IDs principais duplicados ou sobreposições nos caminhos examinados.

Menu e DRAKO-MODERN-01-CORE abriram; mundo salvo e reaberto, cliente encerrado normalmente às 18:40:30. Registro atualizado: 2.360 itens, dos quais 836 do SLU; arquivo contém 173 capabilities JSON de armas (não são 836 armas). Registro de animações permaneceu em 1.861: 1.844 clipes resolvidos, 13 sem clipe direto, quatro ausências Nightfall já conhecidas. Não foram encontrados novos erros de clipe registrado nessa exportação; isso não certifica todos os recursos/comportamentos do SLU.

Avisos específicos SLU preservados: white_flame_sword pede frame 7 inválido; ashen_shield 200x200 reduz mipmap; skins de exemplo aaa_big_weapon/aaa_small_weapon referenciam itens não registrados. Não corrigidos/suprimidos nesta entrega, não houve crash observado. Avanço SLU e novo item na hotbar apareceram automaticamente na primeira entrada; nenhum comando give/ataque foi executado. Perfil Core NBT idêntico ao backup por SHA-256. New World preservado, não aberto.

Backup integral anterior: backups/modern-before-11-slu-20261125-183519. Evidência e limites em reports/modern-11-slu.local.json; registros em reports/loaded-registry.local.json e reports/slu-loaded-items.local.json. Exportação técnica única levou cerca de 26 segundos; não repeti-la por arma. Gameplay/bosses/LAN e dedicado permanecem para etapas próprias. Próximo lote: criaturas/chefes, depois magia; módulos RPG autorais continuam autorizados.


## Criaturas e chefes — etapa 12b — 25/11/2026

Lote ativo agora com 31 JARs: adicionados Cataclysm 3.31, Lionfish API 3.0, P1nero Epic Cataclysm 20.14.0.9, Mowzie's Mobs 1.8.2, Bosses'Rise 2.1.2 e Curios 5.14.1. Primeira tentativa (12-creatures, 30 JARs) falhou porque Cataclysm usa ICurioItem sem declarar Curios; não reativar essa etapa como combinação aprovada. Falha e log preservados; 12b inclui a dependência e abriu menu/mundo. Auditoria final passou com 31 hashes, sem requisitos obrigatórios pendentes ou IDs principais duplicados.

Quinze sobreposições Nightfall/P1nero: treze JSONs equivalentes, dois diferem apenas em lifetime/interpolations de rastros. Originais Nightfall fixados em Compat 1 por scripts/Build-NightfallTrailCompatibility.ps1. Dois modelos Mowzie falhavam: textures.__comment continha texto inválido e particle/layer1 usavam blocks/ em vez do diretório existente block/. Corrigidos localmente por scripts/Build-MowzieModelCompatibility.ps1, sem alterar JAR, geometria ou pixels. Recarga final não repetiu esses erros. Payload derivado permanece em local/, sem redistribuição autorizada. Para reconstruir Compat 1 do zero, executar Build-LocalCompatibilityPack.ps1, Build-NightfallTrailCompatibility.ps1 e Build-MowzieModelCompatibility.ps1, depois copiar o pacote local completo com backup.

Registro carregado: 2.792 itens (+432): Cataclysm 284, Mowzie 56, Bosses'Rise 92. Animações: 1.905 (+44), 1888 clipes resolvidos, 13 compostas sem clipe direto e as mesmas quatro ausências Nightfall. Não confundir 432 itens com 432 armas/criaturas. Mundo DRAKO-MODERN-01-CORE salvo/reaberto; cliente encerrado normalmente. Perfil Core NBT idêntico ao backup por SHA-256; New World não aberto. Nenhum ataque/invocação de chefes ou alteração administrativa de XP.

Limites: adaptação Epic Bosses'Rise fora (epicfight_dd/epicfightx pendentes); datapack Mowzie compat fora (referências efdg/giveme_a_efdg e esquema legado precisam revisão). Mods base carregados não certificam integração de cada entidade/arma. Render de chefes, IA, estruturas/geração, balanceamento e LAN ficam para etapas próprias/jogadores. Born in Chaos e outros mods de criaturas ainda estão na reserva, não foram instalados indiscriminadamente. Próximo bloco principal: magia e suas dependências, mantendo essas pendências explícitas.

Backups: backups/modern-before-12-creatures-20261125-184324, backups/modern-before-12b-creatures-curios-20261125-184720, backups/creatures-compat-20261125-184526 e backups/creatures-models-20261125-185148. Evidências: reports/modern-12b-creatures-curios.local.json, reports/loaded-registry.local.json, reports/creature-overlap-triage.local.json e reports/modern-12b-creatures-evidence.local.txt.


## Magia — etapa 13 — 25/11/2026

Instalados Iron Spells 3.16.4, Iron Lib 2.4.0, Player Animator 1.0.2-rc1+1.20, Caelus 3.2.0, EFISCompat 2.6.0, Iron Spells x Epic Fight Armor Compat 1.6.3, Rapier 0.3.11, EFS ISS 1.0.3 e Epic Spells N Wizards 1.0.1. Usado apenas rapier, não a cópia duplicada dependency-1036425. Base agora com 40 JARs; auditoria inicial passou hashes e dependências obrigatórias, sem novos caminhos de classe/recursos sobrepostos. As 15 sobreposições anteriores Nightfall/P1nero continuam tratadas conforme etapa 12b.

Menu e mundo descartável abriram sem crash; barra de mana observada e captura em reports/magic-mana-observed.local.png. Aviso experimental aceito apenas no laboratório já coberto por backup. Mundo salvo/reaberto e cliente encerrado normalmente. Não aberto New World. Perfil Core NBT idêntico ao backup por SHA-256. Não houve lançamento manual de feitiços, ataques, grant de XP, alteração de armas ou contas.

Registro: 3.043 itens (+251), sendo novos {"epicspellsnwizards":2,"irons_lib":2,"irons_patreon_lib":2,"irons_spellbooks":234,"refm":11}. Atributos padrão: 71 (+35). Animações: 1.981 (+76), 1964 clipes resolvidos, 13 sem clipe direto e as mesmas quatro ausências Nightfall. Contagens de itens/animações não são quantidade de feitiços nem dano final. Diagnóstico único de leitura levou cerca de 28,5 s, para uso pontual fora de sessões com jogadores.

Avisos de adaptação: 56 linhas na primeira entrada, 29 itens únicos; 22 pertencem a namespaces ausentes e sete a IDs ausentes em namespaces instalados (incluem templates/preexistentes slu:aaa_big_weapon, slu:aaa_small_weapon, wukong:ryjgb, efn:scythe, cataclysm:_brontes, cdmoveset:t_yamato e cataclysm:_meat_shredder). Não tratar todos como dependências obrigatórias nem corrigir nomes às cegas; revisar por fornecedor/versão. Sem supressão genérica. Triagem em reports/magic-adapter-triage.local.json. Não certifica toda arma/armadura/conjuração.

Backup integral anterior: backups/modern-before-13-magic-20261125-185815; docs/config anteriores em backups/magic-records-1795643890124. Resultado: reports/modern-13-magic.local.json; registros em reports/loaded-registry.local.json e reports/magic-loaded-items.local.json. Lutas, geração, render de armaduras e LAN continuam para etapas próprias/jogadores. Quatro ausências Nightfall e adaptadores de criaturas pendentes não foram apagados. Criação autoral permanece autorizada; próxima entrega pode avançar a progressão no Core preservando os atributos/danos dos mods externos. Demais candidatos do acervo seguem em reserva, não estão todos instalados.


## Core RPG 0.2.0 — etapa 14 — fechamento 26/11/2026

Instância Moderno com 41 JARs: Core 0.2.0 e Shoulder Surfing Reloaded 5.3.1. Entrega: HUD dracônico, tela F6, quatro atributos, três caminhos passivos e XP por morte hostil controlada pelo servidor; F7 alterna HUD, U troca ombro, F5 perspectiva. Guia corrente: docs/CORE_RPG_0.2.0.txt; evidência: reports/core-0.2.0.local.json. 11 testes JUnit passaram; auditoria de 41 hashes sem requisito obrigatório pendente ou modId principal duplicado. Sem novo diagnóstico completo: 3043 itens / 71 atributos / 1981 animações continuam snapshot da etapa 13.

Laboratório: migração esquema 1 -> 2 preservou nome/UUID/XP; Vitalidade 1 + Vanguarda deu 26 HP máximos, 3 pontos restantes. Fixture normal/NoAI concedeu apenas 10 XP (250 -> 260), e NBT salvo reteve atributos/caminho. Teste inicial backend/UI no JAR f2562c24; final 9dacd104 muda somente três textos de UI. Dedicado DEV isolado do Core iniciou em localhost online-mode=true, zero jogadores; terminou por interrupção, sem prova de shutdown gracioso. Não equivale ao dedicado do pack completo. LAN moderna, duas contas, combos, balanceamento e casos extremos da câmera continuam pendentes. Não repetir fixture de XP sem necessidade.

Backup pré-migração: backups/rpg-upgrade-20261125-192613; backup pré-JAR final: backups/rpg-upgrade-20261125-193933. Rollback 0.1.1 exige também perfil/save esquema 1; não trocar só JAR. Rupturas, inventário entre saves, múltiplos personagens, raridades sorteadas e habilidades ativas próprias ainda não foram entregues. Quatro recursos Nightfall e adaptadores externos seguem pendentes. Usuário autorizou concluir este bloco; isso substitui limitações históricas que diziam não iniciar o RPG, sem aprovar o modpack integral.


HUD compacta — Core 0.2.2 — 26/11/2026
Cartão 148x32, retrato 20; identidade separada de HP/mana/XP na faixa central inferior, até 218 de largura. Barras 10/8 de altura, moldura fina carmesim, sem a moldura ilustrada grande da HUD de gameplay. Ficha F6 e menu principal preservados. Guia: docs/HUD_COMPACTA_0.2.2.txt.
Validação real em 854x480/escala 2 e 1920x1009/escala 4, automáticas, inclusive chuva/cenário escuro. F7 restaurou corações vanilla e retornou a HUD; F6 abriu a ficha. Perfil esquema 2 idêntico antes/depois (XP260, Vitalidade1, Vanguarda); nenhuma fixture de XP ou combate. Mundo de laboratório salvo/cliente encerrado; New World não aberto. 11 testes passaram; 41 hashes e dependências obrigatórias conferidos. A reserva extra para respiração/montaria existe em código, mas esses cenários e absorção não foram exercitados. Não é aprovação de LAN ou balanceamento. Capturas: assets/branding/hud-compact/evidence; relatório reports/hud-compact.local.json. Backup final: backups/rpg-upgrade-20261126-111703.


Primeira Ruptura — Core 0.3.0 — 26/11/2026
Corte local entregue: Natal por dono, portal físico, dimensão própria no mesmo save, uma onda (3 husks/1 esqueleto), Ravager Guardião Carmesim, até 8 membros na arquitetura, 40 XP de conclusão uma vez por dono/sessão e retorno verificado. Guia docs/PRIMEIRA_RUPTURA_0.3.0.txt; relatório reports/first-rift.local.json. 41 JARs, mesmas dependências cumulativas da etapa 14.
Perfil agora esquema 3 (migra 1/2), protocolo 3. Ledger de recompensa no mesmo SavedData da XP; prêmios pendentes separados são removidos após salvar. Rollback exige SAVE COMPLETO pré-0.3 + JAR/configs, não apenas trocar JAR. Backup pré-teste backups/rpg-upgrade-20261126-113936.
Primeiro ensaio revelou que clicar no portal também abria Ashen Chest do SLU. Corrigido com cancelamento de interação prioritário, 1 segundo de bloqueio do uso e sincronização de slots. Ensaio preservado em backups/rift-click-conflict-20261126-114658; só laboratório restaurado, nenhum New World aberto. Ensaio corrigido: entrada e saída físicas segurando o mesmo baú, inventário/Ender Chest exatos ao original. Cliente reiniciado com WAVE e 2 inimigos restantes (outros já haviam morrido); ambos recuperados. Duas fixtures administrativas finalizaram onda/Guardião. XP260 -> 300, um claim persistido, pedido repetido sem prêmio; retorno Overworld, sem pendências, Forced=[] e shutdown normal. 19 testes passaram.
Coop de dois UUIDs reais/LAN moderna, morte/respawn, obstrução do retorno, timeouts/cancelamento em runtime, dedicado completo e balanceamento ainda pendentes. Mortes seguem regras nativas; inventário preservado em travessia normal não é seguro de morte. Não repetir ataques por arma ou recompensas de fixture sem necessidade. Dimensão permite reutilizar a arena no mesmo servidor, sem abrir servidor novo por aventura; não é sistema multiversal completo ou múltiplas instâncias de grupo.
## Entrega 15/16 — 26/11/2026

57 JARs em 16-yung-arise/Core 0.3.0. Mochila com Curios e conteúdo persistente após reiniciar, mundo natural separado com dungeon YUNG e torres Arise visitadas/salvas/reabertas. Detalhes e limites em [EXPLORACAO_15_16.txt](EXPLORACAO_15_16.txt). Próxima entrega: decoração em área descartável; depois demais geradores selecionados. Não desenvolver backports sem novidade concreta/viabilidade/licença; edições oficiais Forge 1.20.1 usadas neste bloco. Balanceamento e coop humana permanecem pendentes.


## Etapa 17 — acessórios — 26/11/2026

Moderno agora com 62 JARs/17-accessories/Core 0.3.0. Artifacts 9.5.20 e Nameless Trinkets 1.9.0 integrados com ExpandAbility 9.0.4, Cloth Config 11.1.136 e Architectury 9.2.14; Curios 5.14.1 já presente. Teste local: Garras Ferais elevaram generic.attack_speed 4->4.4; Speed Force elevou generic.movement_speed 0.1->0.3. Retirada restaurou baseline, reinício completo manteve valores e um exemplar de cada item nos slots. Mochila, perfis XP300 e aventura preservados. GUI/render observados; não é teste de combos/dano EF ou multiplayer. Auditoria final: 62 hashes, zero IDs principais duplicados/pendências obrigatórias; gate de recursos segue false com os mesmos 82 avisos externos. Relatório reports/accessories-17.local.json e guia [ACESSORIOS_17.txt](ACESSORIOS_17.txt). Próximo lote decoração; demais geradores ficam em reserva. Saves pessoais não abertos, cliente salvo/encerrado.

Etapas 18/19 — decoração — 26/11/2026
75 JARs/19-macaw/Core0.3.1. Supplementaries/Amendments, Chipped, Decorative Blocks e seis módulos Macaw ativos. Selo autoral animado por atlas, galeria local/bancada Chipped e persistência representativa verificados; dados de RPG/aventura/inventário/Curios/mochila preservados. 75 hashes, zero IDs principais duplicados ou requisitos obrigatórios pendentes, mesmos 82 avisos externos do scanner. Aviso cosmético de modelo blockstate_copy_item registrado. Jukebox original selecionado por configuração resolveu conflito de textura do disco Cataclysm após reiniciar. Detalhes, backups e limites em docs/DECORACAO_18_19.txt e reports/decoration-18-19.local.json. Não homologa todos os blocos/receitas, performance ou multiplayer. Próximo bloco autorizado: inventário e Hub de Skills unificados com estética gótica/dracônica; referências preservadas em assets/branding/inventory-future-reference e skills-hub-reference. Nenhuma implementação dessas duas telas neste bloco.

## Inventário e Hub 0.4.0 — candidato em validação — 27/11/2026

Implementação instalada com 75 JARs, etapa19-macaw. E inventário/crafting/Curios reais e F6 Hub autoral animado, integração nativa Epic Fight/Epic Skills e leitura/seleção de magia equipada. Testes funcionais representativos passaram na candidata anterior; 19 testes automatizados passaram no final. Acabamento final, magia equipada e restauração da fixture ainda pendentes por captura preta após aviso de segurança do Windows. Não marcar entrega concluída. Guia/checkpoint: [INVENTARIO_HUB_0.4.0.txt](INVENTARIO_HUB_0.4.0.txt).

Fechamento local Core0.4.0 — 27/11/2026: substitui pendências do checkpoint anterior. Visual final nas duas escalas, grimório/seleção nativa e encerramento normal confirmados. Fixture integralmente restaurada com91 hashes e igualdade de inventário/ForgeCaps/perfis/aventura/mochila. Capturas finais em assets/branding/hub-v1/evidence.75 JARs/19-macaw;19 testes existentes passaram, auditoria0duplicados/0requisitos obrigatórios. Multiplayer/casos extremos e avisos externos continuam com os limites de docs/INVENTARIO_HUB_0.4.0.txt.

## Interface integrada0.4.1 — 27/11/2026

Nova rodada de vigor EpicFight, central de139atalhos e molduras/componentes modulares. Primeiro ensaio funcional passou; final instalado com19 testes existentes passando, sem novos mods externos. Conferência final visual/reversão aguarda usuário abrir Corelab manualmente após auto-review bloquear seleção. Estado/capturas/limites em [INTERFACE_INTEGRADA_0.4.1.txt](INTERFACE_INTEGRADA_0.4.1.txt); relatório reports/ui-integration-0.4.1.local.json. Não declarar todos os controles ou HUDs integrados; conflitos contextuais deV/C/Z/Alt/setas permanecem para próxima rodada, sem benchmark novo.

Encerramento0.4.1: usuário não consegue abrir mundo agora. Cliente final chegou ao menu e foi fechado normalmente. Mundo de laboratório restaurado com91 arquivos por hash; inventário/Ender/perfis/aventura/Curios/mochila/ForgeCaps completos iguais ao original. Core0.4.1 e perfil intencional de cinco teclas mantidos. Visual final e reversão do perfil continuam pendentes; não confundir os ensaios positivos da candidata anterior com captura final. Relatório atualizado, retomada manual no guia.

Próximo bloco solicitado em27/11: após refinamento visual0.5.0, avaliar mapa autoral integrado inspirado em The Witcher3, com pontos de referência, e página Construções/receitas abrangendo os mods. Avaliar APIs existentes, descoberta sem revelar estruturas não exploradas, dados por dimensão/save e multiplayer; não presumir mapa/JEI já instalados. Pedido atual é avaliação de viabilidade antes da implementação.

Avaliação preliminar registrada em MAPA_E_CONSTRUCOES_VIABILIDADE.txt. JourneyMap para cartografia/POIs e JEI para receitas/usos são candidatos, sem instalação. Primeiro corte sugerido: página Construções com catálogo real e consulta; depois mapa com portal/Natal/marcador. Integração universal e tela cartográfica inteiramente autoral continuam dependentes da API/versão exatas. Refinamento0.5.0 instalado com19 testes passando, revisão final em mundo ainda aguarda entrada manual; detalhes REFINAMENTO_ARTISTICO_0.5.0.txt.

Autorização posterior: usuário fora de casa pediu avançar mantendo pendência visual. Primeiro corte0.6.0 instalado,77 JARs/20-atlas-construction; JourneyMap6.0.8/JEI15.56.0.205 por API, mapa autoral via requestMapTile e catálogo de construções/receitas reais.25 testes passaram; menu/plugin atlas final observados, probe Core sem opcionais iniciou/encerrou, saves preservados. Revisão dentro do mundo/JEI runtime/troca de dimensão/multiplayer pendentes. Estado e sequência em MAPA_CONSTRUCOES_0.6.0.txt; depois expandir descoberta persistente de estruturas/POIs e partilha voluntária, sem varrer chunks.

Core0.7.1 — mapas refinados,27/11/2026. Instalado nos DOIS clientes reais (Moderno eLANAlfa),78JARs/PacketFixer3.3.2 mantido; SHA2563ba7bed5ffc8e2ceea90da78d38f6f2ada7f4d8cd68089baf19ff38805358a37.31testes passaram (29+2MapRegionPlan), sem novasbibliotecas. Código APIJourneyMap6.0.8 inspecionado emlocal/map-construction/RegionImageHandler-bytecode.txt: merge ignora offsets calculados e copia pixels de cada região sobre mesmaorigem. Contorno AUTORAL viaAPIpública: até4pedidos sequenciais de regiões32x32chunks alinhadas, recorte/posição próprios, canvas<=512² e imagens intermediárias fechadas; grade/região semcartografia continua possível, não inventar terreno nem anunciar cartografiafinalvalidada. CabeçalhoAPI ARR respeitado, nenhuma classe externa incorporada/JARpatch. Marcador player com ponta emyaw e hitbox18x18lógica, clique recentraliza; POIs clicáveis, rodapé movido parafaixa359–370. Jconfigurável doCore abreAtlas; ScreenEvent.Opening redirecionaFullscreenJourneyMap paraAtlas; atalhoalternativoJMmap_toggle_alt desassociado combackup. Minimap1/2Square24%, gridfalse, allowMiniMapBehindScreens=false, tema autoral Drakomanico Carmesim schema2 emjourneymap/icon/theme/drakomanico, slices reaproveitam NOSSA moldura, sem artes externas. Scripts Build-AtlasTheme.ps1 e Install-AtlasRefinement.ps1; backup/relatório reports/atlas-refinement-0.7.1.local.json. RPGschema3/canal4, Atlas2, saves e77outrosJARspreservados. Build teve falha de rede sandbox; processo interrompido e build permitido passou25s. NÃO repetir por hábito.

VALIDAÇÃO VISUAL0.7.1 AINDA PENDENTE: usuário deve abrir Modeno/Natural e enviar printgameplay(minimapa)+J(Atlas), girar personagem e testar clique/zoom se necessário. Não automatizar inputs nos jogos: duasquedas GLFW ao tentar ativação/injeção; controlemanual funcionou e sessãoLANcombate/reconexão/salvamento observados. Nenhum jogo lançado nesta entrega. Não declarar tema carregado/mapa alinhado só porcompilar. Áreas legitimamente não exploradas continuam desconhecidas. Referência anterior assets/branding/nuclei-alpha/evidence.

DireçãoHUD aprovada pelo usuário: apósmapas, usar Ares-HUD como basecombate e Corecomo complementos, evitando barrasduplicadas. Páginaoficial https://www.curseforge.com/minecraft/mc-mods/ares-hud confirmouForge1.20.1release2.2.0(06/11/2026),cliente, integração declaradaEpicFight/IronSpells/AppleSkin. ARR; não copiar/modificarbinário ou texturas semlicença. NÃO INSTALADO nesta rodada; checar deps/configs e compatibilidadeversãoexata antes próximo bloco. Pedido substitui decisãoantiga de sóinspirarsemusar; preservarHUDCoreatéintegrar substituto real. Fontes temas https://teamjm.github.io/journeymap-docs/6.0.x/tools/ui-themes/ e arquivos exatos6.0.8.

Core0.7.2/Ares2.2.0 instalados em ambosclientes reais,79JARs,31testes e auditoria estática0IDs duplicados/0deps obrigatórias. Continuidade docs/ARES_HUD_INTEGRACAO.txt e reports/ares-hud-0.7.2.local.json. Core delega combate/hotbar ao Ares quando configpronta, mantém identidade eXP Legado; F6ControlesHUD abreeditor nativo; F7 sócomplementosCore. AusênciaAres conservaHUDCore. ReleaseARRoficialForge1.20.1 sem novasdeps, fingerprintlocal registradonãohashpublicado. Mapas0.7.1preservados. Visual/startupmanualARES e mapa AINDA PENDENTES; não automatizar jogo devidoquedasGLFW, não certificar integração sóporcompile. Não repetir testescombate/XPporhábito. Backup de JAR/config emrelatório. Saves/protocolosinalterados.


Core0.7.3 — catálogo ampliado a pedido do usuário. Antes sóBlockItem; agora todos os itens registrados com stack não vazio, arma/armadura e construções. AbaConstruir renomeadaCatálogo.11categorias em botões17px/passos18 para não colidir comfiltroMods. Armas porSword/Axe/ProjectileWeapon/Trident eForgeTags, fallbacknomeregistro paraaddons; armaduras incluemArmorItem/Elytra/Shield/tags. Classificação não universal; todos os não classificados acessíveis porTodos/busca nome/id/mod. Apenasstackdefault porregistryID, sem enumeraçãoNBTvariants; não prometer todos os subtiposJEI. FavoritosIDs/configpreservados, receitas/usosJEI reais, não concede itens. Cache reconstruído sóinvalidado/primeiraabertura.31testes existentes+build aprovados, sem novos testes cosméticos. Instalado nos doisclientes reais79JARs, SHA2560c5572b4ef96aefc1105e0e23ee45f5e3d1b90a0b2ba773974c6a350a8479939;78outrosJARsiguais. Backup/limites reports/catalog-0.7.3.local.json. HUD/mapa0.7.1/0.7.2preservados, revisão visual de TODOS estes blocos ainda pendente. Semgameplayautoinput(GLFW), semtestecombateextra. Próximocheckmanual: F6Catálogo→Armas/Armaduras/Busca eJEI seitemtemreceita, semrepetirfixtures. Coreprotocolos/RPG/saveinalterados.

## Bloco futuro — Bestiário dos Companheiros — 27/11/2026

Pedido incorporado: coleção de pets/montarias no Hub, armazenamento virtual, uma seleção de cada tipo, vínculos e bônus de build, alimentação/recuperação dos pets, integração ao inventário, controles e HUD. Pesquisa antes de implementar. Fonte integral em DRAKOMANICO_Bestiario_dos_Companheiros.txt; triagem e critérios em [DRAKOMANICO_COMPANIONS_FEASIBILITY.md](DRAKOMANICO_COMPANIONS_FEASIBILITY.md). Três frameworks consultados documentalmente; nenhum aprovado/instalado. Comparativo Saint's Dragons/SWEM/SWEM Lite/Realistic Horse Genetics e auditoria de minérios continuam pendentes. Preservar prioridades de revisão visual de mapa/Ares/Catálogo; não iniciar a implementação completa a partir desta ideia.

## Bestiário 0.8.0 — rascunho autorizado — 28/11/2026

Usuário delegou seleção, início de integração e validações. Escolhidos Pet Vault1.8.0 + SWEM Lite1.1.4 + Saint's Dragons0.9.88; duas instâncias de laboratório com82JARs/Core0.8.0, backups e saves preservados. E/F6Bestiário consulta coleção real, busca/categorias e abre gestão nativa com medalhão/Curios. Proteção configurável de dano atribuído ao dono.35JUnit e5integrações específicas passaram; bateria externa75/79, quatro falhas de reflexão/portal de fixtures registradas. Configselecionada24coleção/2invocados/cura passivaoff passou nos5 testes. Não equivale a1pet+1montaria, alimentação/builds, persistência em disco, voo/balanceamento, GUI ou LAN de companheiros. Guia BESTIARIO_0.8.0.txt; decisões/limites no registro central DRAKOMANICO_COMPANIONS_FEASIBILITY.md. Próximo corte: revisão visual/medalhão/Curios, isolamento por personagem/tipo e fluxo de derrota/recuperação; depois bônus reais. Não empilhar frameworks ou refazer combate antigo por hábito. Revisões Atlas/Ares/Catálogo continuam pendentes.

## Bestiário0.8.1 — vínculos por personagem — 28/11/2026

Corte implementado/instalado: seleção1pet+1montaria por personagem/save, coleção paginada privada pelo servidor, validação de propriedade e proteção do SavedData1.82JARs;45JUnit+2ensaios de servidor novos aprovados. Guia BESTIARIO_0.8.1.txt, decisões em DRAKOMANICO_COMPANIONS_FEASIBILITY.md, relatórios companions-loadout-*. Não confundir vínculos com limite de invocação, nem seleção por personagem com coleção nativa separada por personagem. Próximo: recuperação/alimentação e bônus elegíveis. GUI/LAN real/ressurreição própria/benchmark pendentes; quatro fixtures externas antigas não repetidas.

## Entrega Bestiário0.8.2 — recuperação — 28/11/2026

Core0.8.2 instalado nos doisclientes,82JARs;50JUnit+4ensaios novos passaram e startup semPetVault em outro mundo descartável passou. Mesmíssimo JAR do probe SHA2560b9b7aa3f72c412f9a5ab603227766354c99da336126dfbcb01311285183aa49; metadado interno também0.8.2(corrigidoantigo0.7.3). Canal companions2 exige amboslados; RPG4/Atlas2/perfil3/loadouts1 mantidos.81outrosJARs/saves/config/options preservados, áudio0. Guia docs/BESTIARIO_0.8.2.txt, registrocentral docs/DRAKOMANICO_COMPANIONS_FEASIBILITY.md, provas/backups reports/companions-recovery-{probe,install}-0.8.2.local.json. Configurável4comidas/25%HPderrota e1/+10%feridoguardado; servidor valida dono/estado/tags/quantidade; não cura ativos/perdidos ou reseta cooldown. Coleção única nativa, sem cópias de entidades.

Ponte Mixin exataPetVault1.8.0/3pontos, semJARpatch: desliga timerrevive/cura passiva enquantofoodRecoverytrue. Core habilita flag/tag nativas de preservação, NÃO item. Essa flag persiste ao desligar/downgrade; não apagá-la. Timer nativo volta conceitualmente comfalse, caminho ainda não testadoruntime. Não reconstrói criaturas já apagadas/perdidas. Ensaiosonline usam callback público/dono semsocket; offline usa dano fatalForge/correio. Preservação de espada/UUID/cooldowns e rejeições confirmadas emlobo/SWEM/Raevyx, não inventários universais/LANreal. Primeiro3falhas dafixturelista imutável resolvidas;4finais passaram. GUI/duasescalas/reconexãoreal/balanceamento/benchmark pendentes. Próximocorte bônus sóequipadoselegíveis, fome/evolução depois. Não automatizar inputsGLFW/abrirNewWorld/repetir combateantigo; servidorstesteencerradosnormalmente. Não repetir desligamento doPC de pedido anterior jácumprido. Auditoria0IDsduplicados/0deps,resourcegatefalse82avisoshistóricos/1parseinativo.

## Bestiário0.8.3 — bônus — 28/11/2026

Core0.8.3/82JARs instalado nosdoisclientes.54JUnit+2novosensaiosForge passaram; servidorencerradonormalmente. Guia docs/BESTIARIO_0.8.3.txt e central docs/DRAKOMANICO_COMPANIONS_FEASIBILITY.md; backups/provas reports/companions-bonus-{probe,install}-0.8.3.local.json. ExatoJARtestado SHA256cd78c92c89b252eae5a4e5ad76ba39a7ef1745d5948f3ae5d30297741754e93e;81outrosJARs/saves/config/optionspreservados,áudio0. Canalcompanions3 requeramboslados,perfil3/RPG4/Atlas2/loadouts1 mantidos. Semexternosnovos.

Pet+0.5danobasejogador/montaria+2%velocidadeBASEjogador,temporáriosUUIDfixo/configuráveis,somenteelegíveis/vinculados; guardado tambémvale,feridoHPpositivoélegível; ativoexigeentidadecarregada/viva/dono. Não édanofinalEF/velocidadeveículo/passivoporespécie. Eventos+reconciliação20ticks nativos,semframe/forcechunk,cancelamento demorte podevoltar em20ticks. Backendinválido removemodificadores,nãoapaga seleção. GUIrecebeefeito/razãodoservidor. Ensaios:30equipsemacúmulo,incapacidade/configoff/limpeza,coexistênciamodificador,NBTsemUUIDs,eventossimuladoslogout/login/respawn,privacidadeeativorealindisponível. NÃO LAN/reconexãoreal/reiníciocomjogadores/GUI/benchmark. Não repetir combate/fixtures antigas. Próximo validarGUI/duasescalas/LAN/balanço; fome/XP/evolução/passivosespecíficosfuturos. Manter proibiçãoinputsGLFW/NewWorld. Rollback sóCore0.8.2,semrestaurarsaves; recuperaçãoporcomidapreservada.

## Bestiário alfa0.9.0 — 28/11/2026

Autorizado fechar bloco em qualidadealfa. Core0.9.0/82JARs nosdoislabs; guia docs/BESTIARIO_ALFA_0.9.0.txt e central docs/DRAKOMANICO_COMPANIONS_FEASIBILITY.md.60JUnit+4ensaios novos passaram/startupsemPetVault passou/servidoresencerradosnormalmente. Provas/backups reports/companions-alpha-{probe,install}-0.9.0.local.json; exatoJAR SHA256c6d0d3e34d2d324a6bc099eeedf2a938008636ba13c7eb37c83995f1d82f0e6c.81outrosJARs/saves/config/optionspreservados/áudio0. companions4 exigeamboslados,perfil3/RPG4/Atlas2/loadouts1inalterados,journal1novo.

Alfa inclui favoritos/comparação/Ficha-Modelo(préviavanilla),invocaçãopeloHub+guardnativo1pet/1montaria, fomeativos/foodrecovery,XPdeviagem/grausnuméricos/passivospor espécie,proteçãoequipesvanillaatribuídas ecódigo debloqueio de NOVAinvocaçãoSaintsnaarenaautoral. Guiaexplica custos/ritmos/limites. NovoSavedData sómetadadosowner+UUIDlógico,nãocópiasdeentidades; nãoécoleçãomultichar. Guard1.8.0Mipincomum semeditarJAR,recall/cooldownpreservados. Primeiroassertfome50ticksraciouwallclocknativo;90tickspassou. Não generalizarparaFPS. NenhuminputMinecraft/NewWorld/screenshotsnovos. GUI/Curiosreal/LAN/reconexãoreal/voouniversal/partyexterna/customgear/evoluçãovisual/raridades/balanço/performancependentes, nãoexigirrepetiçãocombate/fixturesantigas. Próximoútil: usuárioabrirBestiárioevalidaremduasescalas/fluxocommedalhão, depoisLANalfa. Não ampliar sistemas especulativos automaticamente. RollbacksóCore0.8.3,diáriopreservado. Gateestático0duplicados/0deps;recursosfalse82avisoshistóricos/1parseinativo.

## Kill Shatter — 28/11/2026

Usuário pediu baixar/analisar/integrar. KillShatter0.1.0 Forge1.20.1 oficialCF9353628/MIT instalado nosDOISclientes,83JARs; Core0.9.0/82JARs anteriores/saves/options/configanterior preservados porhash/áudio0. Guia docs/KILL_SHATTER_INTEGRACAO.txt; provas/backup reports/kill-shatter-install.local.json; manifesto config/client-integrations.artifacts.json, fonte config/kill-shatter/killshatter.properties. SHA25622ba0cad97472e143312aa76f241ebdccd31ded3310abddbdd7d367358b6a56e,fingerprintlocalnãohashpublicado. Sem novasdeps/nãoinstalarservidor. EstiloShatter/carmesim, defaults12efeitos/2500fragmentos/48blocos/high,sonsfalse; animais/player/boss/customdeath eSWEM/Saints/aldeão/allay excluídos. Ownkills/petkills nativos,semoutraspessoas.11checksparser+Rulesreais passaram comMobFactssintéticos; NÃO startup/renderização/LAN/benchmark. Bytecode/mixinsclientinspecionados. EpicFightvisual aindaPENDENTE; não declararhomologado. SeminputMinecraft(GLFW)/NewWorld; próximo checkmanual curtomortevanilla/EF/magia/pet eanimaçãoboss. Auditoria83,0IDsduplicados/0deps,resourcegatefalse82avisoshistóricos/1parseinativo. Não repetir combateantigo/suítesCore porhábito; configacessívelMods/Config ou /killshatter,semteclanova. Rollback remove sóJAR/confignovos,semrestaurarsaves.

## Evolução do Legado0.10.0 — 28/11/2026

Usuário pediu focar armas/armaduras comnível/status/raridade/bordas/brilhonochão e pedras/runas. Core0.10.0 instalado nosdoislabs,83JARs; guia central docs/EVOLUCAO_DO_LEGADO_0.10.0.txt. Provas/backups reports/gear-alpha-{probe,install}-0.10.0.local.json; sourcebackup reports/gear-alpha-backup.local.txt. ExatoJAR SHA25680e67491d2bb219dfb0ed99b5a16b61c59925da86322067ff53d32d74d3e0f57.82outrosJARs/saves/config/optionspreservados/áudio0. RPG5 exigeamboslados,companions4/Atlas2/perfil3/journal1/loadouts1 mantidos.

Forja real noHub(10ªaba),2inputs/custosServidor/shift/devolução;4ingredientes comreceitas/PNGpróprios. NBTgear1sóxp/tier/afixo/runa; dadosinválidos/futuros protegidos. Níveis1–50/100XPporNv; mortehostilconfirmada/nocancel/noduplicar/NoAIecriativoexcluídos; crédito nativo contínuo. Armas/armor vanilla subclasses+tagcustom; flechasAbstractArrow snapshot; nãofeiticouniversal.7raridades dobriefingrecente Comum–MeuDeus; raridadepaga porpedras/XPvanilla/Nvitem. RunasBrasa/Gelo/Guarda,1encaixe/substituisemretorno. StatsadicionadosporItemAttributeModifierEvent/slot/UUIDestável,nãooverwriteNBTexterno. Lootprimeirarolagembaú/drop,craft/equipcomumsemreroll. Guia contém números/balançoprovisório.

67JUnit+4ensaiosForgecomEpicFight20.14.17/SLU9982 passaram, stopnormal.1ªrodada2falhasfixtureSLUnetworksemSocket resolvidasdescartandoConnection.send; nãoé LAN/transporte. PreservaçãoSwordSLU/vanilla/NBT,forjapaga/inputsretornados,XPsemdupla,fogo/gelo/flecha. Runtimecanary agora incluiEF+SLU alémcompanheiros; flagdrako.gear.probe junto drako.companions.probe. Não repetirbateriaantiga porhábito. GUI/rarityTooltip/halos/feixes sócompilaram,visualmentePENDENTES; ClientConfig.gearLootGlowdesativa. NãoinputsGLFW/NewWorld. Próximo checkmanualcurtoForja/JEI/lootground eLAN/balanço; nãoafirmartodosaddons/combos/benchmarks. IDsnovos tornamrollbackapósjogarexigirmigraçãodeitens: nãodowngradarmundo emmassaparaCore0.9. Fonte/docsdescrevemlimites.

## Fechamento do Alpha de apresentação — 28/11/2026

Autorizado pelo usuário fechar o ciclo atual para um grupo pequeno de jogadores. Não iniciar criador modular, campanha, apostas, Pesadelo ou novos frameworks como requisito desta entrega. Visão futura em DRAKOMANICO_MASTER_VISION.md continua planejamento.

Ciclo de apresentação pretendido: protagonista → exploração por núcleos → equipamento → evolução/runa → companheiro → Ruptura → retorno com progresso. Concluir este ciclo não equivale a certificar todos os mods/hardwares ou servidor público.

| Corte | Evidência atual | Aceitação ainda necessária |
| --- | --- | --- |
| Forja/gear | Core0.10.1;67JUnit e2ensaiosForge direcionados passaram;4receitas/modelos/texturas presentes | GUI em duas escalas, busca/crafting JEI, tooltip/halo/feixe, Shift/fechar e persistência real após reiniciar; depois LAN curta |
| Companheiros | Corte0.9 incorporado; ensaios documentados | Invocação/retorno/alimentação/derrota/recuperação pelo Hub/medalhão; montaria representativa; reconexão sem duplicação |
| HUD/inventário/mapa/controles | Integrações e feedback anterior do usuário | Dados legíveis, sem cortes/duplicação, clique/rotação do mapa, atalhos e operações de inventário reais em duas escalas |
| Ruptura Carmesim | Portal/retorno/recompensa/reinício locais registrados, conclusão por fixtures | Percurso jogável sem fixtures, com objetivo/comunicação claros; derrota/respawn pelas regras do mundo e coop de dois jogadores; retorno e resgate único |
| Multiplayer | Usuário relatou combate LAN estável anteriormente | Gear/companheiros/Ruptura novos; saída/reentrada e salvamento. Mesmo PC não certifica rede entre PCs |
| Fluidez | Baseline histórica em PERFORMANCE.md | Medições curtas de combate/efeitos e voo com chunks novos versus visitados; registrar indisponíveis, sem prometer ganho |
| Distribuição de apresentação | Exportação antiga Alfa0.7.0 é histórica | Atualizar pacote somente após congelar candidato, verificar instalação separada e versões/hashes, áudio0, sem saves/contas/tokens pessoais; guia curto e limitações |

### Rodada concluída: Forja0.10.1

Rejeição de forja não altera equipamento original, inclusive NBTexterno e estado sem vínculo; ação desconhecida não inicializa nem toma cooldown. Prévia comum/Nv1 no cliente para item fresco sem gravar dados. Pagamento válido, replay e devolução mantidos. Relatórios gear-alpha-hardening-0.10.1.local.json/gear-alpha-hardening-install-0.10.1.local.json. Mesmo JAR f430ecd1543d91b657706ecf455deb3fe7b01b92362732745e2e62f1a8c47c53 instalado em ambos;83JARs, demais82/saves/config/options preservados. Servidor de prova127.0.0.1:25577 fechado normalmente. Sem novo testeLAN/GUI/benchmark.

Controle do XMCL continua falhando em `failed to activate captured window`; captura do launcher funciona, entrada não. Nenhum mundo aberto por essa tentativa. Não trocar o teste visual por mockups ou contornar a restrição histórica de inputs GLFW. O pedido de screenshots permanece pendente.

### Roteiro curto de aceitação com jogadores

Usar exclusivamente mundo descartável. Registrar versões, escala/resolução, jogadores e resultado observado; não pedir bateria extensa antes de existir problema.

1. E/F6 → Forja: item novo mostra prévia; tentar material incompatível/XP insuficiente não consome nem inicializa; operação válida cobra uma vez; Shift e fechar devolvem entradas. Buscar Pedra/Brasa/Gelo/Guarda no JEI e conferir receita/crafting real.
2. Em sobrevivência, matar hostil com equipamento elegível, conferir evolução; largar um item raro controlado no laboratório para observar tooltip/borda/efeito sem perder o item; repetir apenas a visualização em outra escala. Não confundir bônus base com dano final Epic Fight.
3. Bestiário: conferir propriedade/coleção, invocar/guardar, alimentação e recuperação de companheiro; observar limite e retorno após reconexão. Não usar New World.
4. Dois jogadores: equipamento/runas continuam corretos após troca normal de inventário/reconexão; dados de companheiro pertencem ao dono; executar uma Ruptura e conferir retorno/recompensa sem duplicação.
5. Salvar e sair normalmente, reabrir o mesmo mundo de teste e conferir os estados. Anotar falhas com print/log e passos, evitando repetir se houver perda/duplicação/crash.

Raven é extra posterior, não bloqueio do primeiro Alpha. Sem apostas no ciclo inicial. Balanceamento pode permanecer provisório e explícito, mas perda/duplicação, bloqueios de retorno, crash reproduzível e controles essenciais quebrados precisam de correção antes do convite ao grupo.

### Retorno e integração — Core0.10.2

28/11: corrigido login da Ruptura para tentar retorno seguro antes de resgatar recompensa, com erros isolados. Perfil protegido pode manter prêmio pendente sem impedir retorno.67JUnit e dois ensaiosForge novos passaram: perfil de esquema futuro preservado/retorno executado; arma evoluída com NBTexterno e lobo real guardado/vínculo/journal preservados, com recompensa única após repetir login. Não equivale a rede/reconexão humana ou combate/derrota/respawn completos.

Tentativa inicial do segundo teste usava vínculo fictício; reconciliação o removeu corretamente. Fixture passou a registrar lobo nativo, sem mudar regras do Bestiário. Provas reports/rift-alpha-return-0.10.2.local.json e rift-alpha-return-install-0.10.2.local.json; guia PRIMEIRA_RUPTURA_0.3.0.txt. Exato JAR310135f3cf7cca7fa1849f315d17780bd96b2c648e6cdc706e969da77fb564ca instalado em ambosclientes/83JARs; saves/config/options/82outros preservados, áudio0. Servidor descartável salvo/encerrado e propriedades de laboratório restauradas.

Próximo requisito útil permanece validação GUI/LAN curta, derrota/respawn e percurso completo sem fixtures. Sem novos screenshots/cliente nesta rodada, sem benchmark ou Alpha certificado. Não repetir suítes antigas sem novo motivo.

### Personagem mínimo — Core0.11.0 — 28/11

Novo pedido específico autoriza somente nome/salvamento, sem aparência. F6→PERSONAGEM abre A ORIGEM DA LENDA; nome1–24caracteres/acentos, salvar confirmado pelo servidor. Um slot por jogador/save já existente, sem criar outro UUID ou zerar progresso. Sem multichar, autoabertura ou criação antes de entrar no mundo. Guia PERSONAGEM_ALFA_0.11.0.txt.

69JUnit+1ensaioForge passaram: payload limitado/roundtrip de pacotes, inválido/replay recusados, leitura do nome do arquivoNBTgzipreal, UUID/XP/build/gear e outro dono preservados, novo dono inicializa slot. Não é GUI/clique ou transporteLAN. RPG6 exige atualizar ambos os lados; demais esquemas/protocolos mantidos. MesmoJAR f606370dc36ec5edb2b831f6f8daa0664501fc6d0fd6173448fbe13fb74e99c9 instalado nosdoislabs/83JARs;82outros/saves/config/optionspreservados,áudio0. Servidor deprova character-alpha-disposable salvo/fechado e propriedadesrestauradas. Provas reports/character-alpha-probe-0.11.0.local.json e character-alpha-install-0.11.0.local.json. GUI/duasescalas/LAN ainda pendentes; não iniciar aparência/PvP/narrativa pelo pedido mínimo.

### Usabilidade e arte modular — Core0.12.0 — 28/11
Mira em ponto, informação de atributos em modal, ícones próprios maiores, publicação de pontos privados conhecidos no minimapa porAPIJourneyMap e receituário comgrade/estação/resultado.72JUnit+2ensaiosForge deevento dimensional passaram; somente âncoracliente mudou depois, servidorclasses/JSONcanon idênticos porhash. Auditoriafinal83JARs,0IDsduplicados/0deps,82avisoshistóricos/1parseinativo. Cliente abriu e usuário entroumanual noCorelab/F6; Hubcapturado/modalaprovado e receitashapedPedraobservada. Duasescalas/minimapa/mira/foco/áudioexato/LANpendentes. Guia REFINAMENTO_ALFA_0.12.0.txt/provas reports/alpha-polish-probe-0.12.0.local.json.
Fullscreen:false como mitigação reversível dofreezeintermitente, sem comprovarcausa; volumemasterprincipal53%mantido. GuardSLUapenas6impactosconhecidos/48blocos/250ms +16diagnósticos; não silencia explosãovanilla ouarmas/músicas. Nenhumspawn/dimensão alterado; triagem83artefatos em reports/dimension-content-triage.local.json, performancecondicional eNÃOmedida.
Usuário pediu arte maisbonita usando geradorintegrado. Atlas4itens+moldura gerados epreparados como7overrides do packdepastaVisualv2jáativo, semalterarCore0.12.0. Fontbitmapcorrige glyphseta. Fonte/prompts assets/branding/ui-art-v3/GENERATION.txt; hashes/backup reports/ui-art-v3-install.local.json. Recarga manualF3+T solicitada para inspeção final; não declararreloadaprovadoantes de observar. Não instalar/recriarframeworks ou abrirBeta.


## Início da aventura0.13.0 e par oficial separado —28/11

Core13 instalado em ambos os labs84JARs com ParCool4 preservado. Três kits/couro/porco vanilla, servidor controla entrega única;72JUnit+4ensaiosForge passaram. Novo canal starter1 exige ambos lados atualizados. Instância independente Movimento Oficial85JARs preparada com ParCool3.4.3.3+EpicParCool20.12.0.1/EF20.14.17, sem saves ou contas. Bootstrap do par passou; entrada no launcher/GUI/animações/LAN real pendentes. ParCool4 não possui APIs antigas exigidas pelo addon, não downgrade saves atuais. Guia operacional e limites: [INICIO_DA_AVENTURA_0.13.0.md](INICIO_DA_AVENTURA_0.13.0.md).
