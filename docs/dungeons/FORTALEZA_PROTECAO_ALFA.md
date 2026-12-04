# Fortaleza — proteção de cenário no servidor

30/11/2026. Candidato Core0.17.0-lab.2, somente cópia isolada. Requer `-Ddrako.fortress.protection=true`; desativado por padrão. Protege exclusivamente a dimensão `drako_fort_test:fortress`, inclusive regiões além da construção. As instâncias habituais não recebem instalação automaticamente.

## Regras implementadas

- Cancela quebra e colocação simples/múltipla pelos eventos Forge, incluindo criativo. Sem exceção automática por operador. Comandos administrativos de autoria como `setblock` continuam possíveis; não são uma rota de jogador comum.
- Remove blocos da lista de destruição das explosões, mantendo a lista de entidades e o dano de combate.
- Bloqueia eventos de griefing e destruição de blocos por criaturas, movimentação de pistões, pisoteio de plantações, criação de novas fontes de líquido e substituições de blocos por líquido/fogo expostas pelo Forge.
- Bloqueia baldes, colocação de blocos, ovos, ferramentas de ignição, pérolas e coro nos eventos de uso previstos. Pérola/coro também têm cancelamento do evento nativo de teleporte.
- Bloqueia usos em blocos que os transformam: ferramentas de escavação/machado/enxada/pá, tesoura, farinha de osso, colmeia/favo, tintas e pincel. Armas, arco, escudo, comida e poções continuam liberados no uso normal; clicar em uma parede não cancela o uso desses itens de combate.
- Somente as seis alavancas existentes dos puzzles, nas coordenadas previstas e com bloco realmente sendo alavanca, aceitam interação com o cenário. Item segurado não é usado ao acioná-las. Eventos já cancelados por outro mod não são reabilitados.

As placas e a alteração de portas pelo controlador não dependem da interação cancelada; não há bloqueio genérico de atualizações de vizinhos/redstone. As portas podem continuar sendo alteradas pelas funções da expedição.

## Limites de compatibilidade

É proteção Alpha pelos pontos oficiais do Forge, **não garantia universal de indestrutibilidade contra qualquer mod**. Mod que modifica diretamente `Level#setBlock`, comandos administrativos, magia que ignore os eventos, prop/entidade decorativa ou transporte próprio precisam de auditoria/adaptador específico. Criar fonte/líquido por acesso direto pode escapar; o hook de substituição por líquido não intercepta toda propagação natural. O cenário não deve receber fontes destrutivas não controladas.

Não desativamos globalmente magia, dano, IA, gamerules ou o mundo exterior. Pets/montarias, interações especiais de entidades e magias destrutivas específicas ainda precisam teste real. A proteção também não implementa a entrada, retorno persistente ou instâncias independentes.

## Evidência

Build: `scripts/Build-FortressProtection.ps1`, preservando o JAR Lab0.17.0-lab.1 e as instalações Core0.16.0. O novo candidato tem identificação própria em `reports/fortress-protection/core-candidate.json`.

Teste unitário de fronteiras valida exatamente as seis alavancas; a suíte completa passa com85 testes. O primeiro build falhou por import de pistão no teste e um teste inicialmente tentou inicializar registros fora do bootstrap; ambos corrigidos, registros preservados. A política de coordenadas ficou independente dos registros do jogo.

Primeiro ensaio Forge passou com jogadores simulados, sem conexão TCP: quebra real via gameMode, colocação real com preservação da pilha, uso real de alavanca, explosão real mantendo terreno e causando dano em zumbi, pistão real bloqueado e controles de quebra/explosão/pistão no Overworld funcionando. Eventos de colocação sem dono/múltipla, baldes, líquidos, mob griefing, uso de itens, pérola e coro foram publicados no barramento Forge para conferir os handlers; isso não equivale a cada ação sendo executada por cliente real.

O segundo ensaio usa outra cópia e acrescenta uso real de machado: tronco permanece intacto e ferramenta não perde durabilidade. Resultado consolidado e hash exato do JAR ensaiado: `reports/fortress-protection/validation.json`. O primeiro resultado fica em `native-first.json`; não representar o ensaio anterior como contendo a verificação adicional de ferramenta.

Harness: `scripts/Run-FortressProtectionProbe.py`, mundo descartável `local/fortress-protection-runtime-02/DRAKO-FORTALEZA-PROTECTION-02`, localhost25588, online-mode=true, sem RCON, sem cliente ou jogadores reais. A cópia anterior01 fica preservada. O harness libera somente os intervalos de carregamento forçado que criou e solicita `stop` normal.

## Análise de desempenho

O handler não registra processamento por frame/tick, não percorre chunks, não cria texturas e não solicita carregamento forçado. Cada evento verifica flag/dimensão e, quando necessário, uma lista fixa de coordenadas ou o item atual. A limpeza da lista de blocos de explosão atua na lista já produzida pelo jogo; não elimina o custo de calcular a explosão. Nenhum profiler permanente foi adicionado.

Essa estrutura evita trabalho contínuo de proteção, mas **não comprova aumento de FPS ou TPS**. O benefício esperado da dimensão depende principalmente de terreno previamente gerado, encontros finitos e liberação de carregamento quando vazia. No ensaio anterior de isolamento houve descarregamento pontual após25s na retomada, enquanto a primeira preparação ainda mantinha o ponto carregado. Não é prazo garantido nem prova de liberação total de RAM.

Próxima comparação: mesma geometria/inimigos/câmera e configurações, proteção ligada/desligada na dimensão (cópias separadas), e depois Overworld versus dimensão, separando cliente de servidor. Jogadores fora mantêm suas regiões ativas. FPS, frametime, TPS/MSPT comparativos, heap/VRAM e ciclo completo com jogadores continuam NÃO MEDIDOS nesta entrega. O tempo do GameTest não é benchmark de gameplay.

Próximos aceites: cliente real/solo/LAN, portas e placas durante percurso completo, magias/ataques especiais dos mods, pets e retorno seguro. Só depois aplicar à distribuição.


## Revisão de segurança031 —02/12/2026

Proteção revalidada com Core0.31.0-alpha.1, ainda opt-in na dimensão de teste.85JUnit e bateria nativa7+1 de reinício passaram. A primeira execução não observou dano da explosão; a fixture agora aguarda o alvo estar indexado e confere sua presença física antes da explosão. Com o alvo válido, dano de combate passou e cenário permaneceu protegido. Nenhum handler de proteção foi relaxado.

Também foram conferidos retorno bloqueado/piso perigoso/dimensão ausente, entrada/desistência da Ruptura e liberação dos quatro chunks próprios; recibos da Fortaleza continuam únicos após reiniciar. A interface da Ruptura ganhou confirmação de saída, e a XP vanilla é ressincronizada após teleporte, sem mudar valores do servidor. Não é integração final da Fortaleza ao Hub nem teste de magias/LAN/performance. Guia e evidências: docs/RUPTURAS_E_FORTALEZA_031.md e reports/rifts-fortress-031/validation.json. Instâncias habituais preservadas.
