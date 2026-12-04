# Arquitetura inicial proposta

Estado: Drakomanico Core 0.1.0 implementa o primeiro protótipo de identidade/progressão dentro do save. As partes multiversais e demais sistemas abaixo continuam como proposta; resultados reais ao final.

## Separação de responsabilidades

O modpack reúne mods existentes e configurações. Datapacks devem atender receitas, loot e dados suportados. Um mod próprio concentra os serviços que exigem código: identidade do personagem, persistência, regras de Rupturas e integração de combate. Começar com um projeto Java e pacotes internos; separar JARs apenas quando houver necessidade concreta.

Cliente: interfaces, entradas, animações e efeitos. Servidor: personagens ativos, inventários, experiência, dificuldade, recompensas e autorização de transições. O launcher gerencia a instalação; não será o banco de dados dos personagens.

## Primeira arquitetura multiversal

Investigar primeiro Mundo Natal e uma Ruptura em dimensões previamente definidas no mesmo servidor. Isso reduz a quantidade inicial de transferências entre processos. Criação e remoção dinâmica de dimensões ficam fora do primeiro protótipo até comprovar sua viabilidade na versão escolhida.

O protótipo não comprovará transferência entre saves ou servidores independentes. Essa arquitetura alternativa exige serviço persistente, protocolo de transferência e bloqueio de sessões entre servidores. Reavaliá-la depois do cenário básico e antes de prometer essa funcionalidade.

## Dados do personagem

Identidade de conta e identidade de personagem são distintas. Um proprietário pode ter múltiplos personagens, cada um com identificador próprio e versão de esquema. Uma sessão deve manter somente um personagem ativo por proprietário, com validação no servidor.

Definir explicitamente a fonte de verdade de cada dado. Inventário vanilla, capacidades de mods, slots adicionais, habilidades e equipamentos Epic Fight não podem ser tratados como equivalentes. Antes de permitir troca de personagem, inventariar os dados dos mods selecionados e testar a captura/restauração completa.

Proposta de transição: registrar intenção e identificador único; salvar estado recuperável; executar a movimentação; confirmar conclusão. Repetir a recuperação de uma mesma operação não pode conceder itens novamente. Nunca restaurar indiscriminadamente um inventário antigo após permitir depósito em baú: isso duplica itens. O contrato definitivo depende do mecanismo real de salvamento do servidor e deve ser testado com falhas.

Para o primeiro protótipo no mesmo servidor, preferir manter o inventário da entidade durante a troca de dimensão, sem copiar e reaplicar itens. Isso não resolve sozinho crash, troca de personagem nem persistência entre servidores.

## Nativo, integração e código próprio

| Necessidade | Caminho inicial | Limite |
| --- | --- | --- |
| Blocos, construção e baús | Minecraft | Saves precisam ser preservados |
| Combate e animações | Epic Fight e addons | Exige versões e teste por integração |
| Receitas, loot e estruturas | Dados suportados e datapacks | Avaliar APIs e geração na versão escolhida |
| Perfis independentes | Código próprio no servidor | Não existe pronto nesta base |
| Rupturas e retorno | Dimensões + regras próprias | Instâncias dinâmicas ainda em pesquisa |
| Controles unificados | Inventário de keybindings + integrações | Eventos de entrada diretos exigem análise individual |
| Party, guilda e NPCs | Pesquisar soluções existentes primeiro | Fora do primeiro cenário técnico |

## Riscos que bloqueiam expansão

- Compatibilidade de versão e licença dos addons.
- Estado de mods externos ausente do salvamento de personagens.
- Divergência entre inventário, baús e registros de transferência após crash.
- Código de cliente carregado indevidamente no servidor dedicado.
- Geração de chunks e estruturas no HD prejudicando a resposta do servidor.

Validar esses pontos progressivamente, sem adicionar todos os sistemas sociais e visuais ao primeiro build.

## Autorização autoral corrente — 24/11/2026

O usuário pediu explicitamente prosseguir com o roteiro e a criação dos nossos mods. Isso autoriza iniciar a etapa autoral A (núcleo compartilhado) e o protótipo B de progressão, mesmo com a validação externa ainda incompleta; as pendências externas continuam abertas. Um JAR modular Drakomanico Core 0.1.0, Java 17, Forge 47.4.28, fonte em mods/drakomanico-core. Não criar vários JARs apenas por organização.

Escopo inicial: personagem protótipo por conta, UUID do personagem separado, nome, XP e nível configurável, com dados controlados pelo servidor e esquema versionado no save. Não é persistência entre saves/servidores, seletor de vários personagens, transferência de inventário, Rupturas, progressão automática por mortes, balanceamento de armas ou solução do Battle Arts. A XP de teste exige permissão administrativa. Inventários e atributos externos não são copiados ou modificados.

Build-DrakomanicoCore.ps1 usa MDK oficial com hash fixado em config/authoring-mdk.json, Gradle 8.8 com checksum e ForgeGradle 6.0.54. Caches em local/gradle-cache. JDK 17 precisa de jdk.net.unixdomain.tmpdir apontando para local/sockets neste ambiente para evitar falha AF_UNIX de loopback. Não alterar configurações globais do Windows por isso. O wrapper JAR do MDK é restaurável pelo script e não deve ser versionado.

Add/Restore-ModernLabStage aceitam também artefatos autorais de config/authorial-mods.artifacts.json por hash, com sourcePath restrito ao workspace. Preservar backups e saves. A compilação e execução precisam ser verificadas antes de afirmar entrega jogável.

## Primeiro mod autoral — Drakomanico Core 0.1.0 (24/11/2026)

Autorização explícita do usuário para criar os mods próprios. Implementado um JAR com núcleo de personagens e protótipo de progressão, sem patch binário de terceiros ou dependência direta do Epic Fight. Fontes em mods/drakomanico-core; instruções em README.txt desse projeto. MDK Forge 47.4.28 conferido; Gradle 8.8 com checksum e ForgeGradle 6.0.54. Build reproduzível por scripts/Build-DrakomanicoCore.ps1.

Seis testes JUnit passaram, sem falhas: limites/curva de XP, isolamento por proprietário, identidade e round-trip NBT, concessões inválidas sem mutação, preservação de esquema futuro e registros inválidos/duplicados, nomes sem controle/formatação.

Instalado após backup na etapa 07 do Moderno, junto dos 21 JARs externos (22 JARs ativos). Menu e mundo abriram. Rotina de cinco comandos criou/consultou perfil, renomeou para Drako Laboratório e concedeu 250 XP por comando administrativo. Consulta direta mostrou nível 3, 250 XP e UUID de personagem separado. Arquivo data/drakomanico_core_profiles.dat gravado; reentrada após reiniciar o cliente em verificação. Nenhum inventário ou atributo externo modificado por este código.

Limites: um personagem protótipo por conta neste save. Não há troca de personagem, inventário independente, persistência entre saves/servidores, ganho automático por combate, raridades, atributos, HUD ou Rupturas. Dedicado e LAN com este JAR ainda não validados; testes do conjunto externo continuam parciais. Dados desconhecidos ou inválidos bloqueiam escrita em vez de serem substituídos por progresso vazio.

Checkpoint autoral concluído: Core 0.1.0 compilado, seis testes JUnit aprovados. Personagem Drako Laboratório manteve UUID b6e1300d-8893-4bd5-bf3c-a8ee85d0ec67, nível 3 e 250 XP após fechar/reabrir completamente o cliente. Apenas singleplayer validado; LAN e dedicado com nosso JAR pendentes. Próximas etapas: validar dois jogadores/autoridade, definir atributos/raridades, ampliar RPG sem alterar automaticamente armas externas. Referências visuais novas em assets/branding/references/user-2026-11-24/DIRECAO.txt. Não afirmar que a skin/arte v1 já incorporou essas referências.


## Prioridade substituída pelo usuário — integração técnica — 25/11/2026

O usuário determinou priorizar mods trabalhando juntos e valores de arquivos/registros, deixando testes reais de combate/jogabilidade para sessões com jogadores. Isso substitui os próximos passos históricos de repetir especiais/combos manualmente. Não retomar esse ciclo como bloqueio de expansão ou da criação autoral. Smoke tests técnicos de inicialização, registros, salvamento e separação cliente/servidor continuam necessários quando a combinação mudar.

Auditoria reproduzível em scripts/Audit-ModIntegration.ps1: 23 JARs ativos com hashes conferidos, 78 dependências explícitas (65 obrigatórias) verificadas por faixas Maven, zero problemas obrigatórios ou IDs duplicados de nível principal. Alternativas embarcadas resolvidas a partir da seleção do último debug.log, sem nova execução. 3.476 declarações JSON no acervo, 393 de arquivos ativos; não equivalem a dano final nem extraem construtores Java. Zero sobreposições nos caminhos de classes principais/recursos examinados não certifica todos os mixins ou registros de código.

Metadados aprovados; recursos pendentes: Avalon merlin_gg.json vazio e 77 animações sem construtor no último carregamento (efn70/cdmoveset5/sword_soaring1/wom1). EFMCompat inativo tem um JSON inválido. Não declarar compatibilidade total, dedicado aprovado ou apagar recursos para esconder erros. Resumo e sequência técnica em docs/INTEGRACAO_TECNICA.txt; baseline com hashes em config/integration-baseline.json; relatórios detalhados em reports/integration-audit.local.json e reports/declared-weapon-skill-catalog.local.json. Próximas ações úteis: corrigir/migrar recursos, exportar atributos do registro carregado e expandir lotes por integração técnica; criação autoral já autorizada e deve preservar valores externos e autoridade do servidor.


Checkpoint 25/11/2026: Core 0.1.1 oferece diagnóstico administrativo somente leitura dos registros/atributos e API pública opcional Epic Fight por reflexão. Não altera valores externos. Persistência permanece esquema 1 do save, por UUID. Sistemas multiversais continuam propostos. Limites em docs/INTEGRACAO_TECNICA.txt.
