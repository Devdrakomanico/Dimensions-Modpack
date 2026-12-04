# Fortaleza dos Quatro Selos — laboratório 0.1

30/11/2026 · Core **0.16.0 preservado** · Minecraft 1.20.1 / Forge 47.4.28.

## Entrega construída

Primeiro blockout funcional em mundo plano novo **DRAKO-FORTALEZA-01**: cinco salas, quatro corredores, entrada dracônica, hall com quatro pedestais, duas alas e santuário. Dimensão física da planta: 96×96, piso Y64; caminho de chegada e saída até Z116. Pedra escura, carmesim, detalhes dourados, correntes e iluminação modular, sem novos mods/texturas obrigatórios.

A lógica é um **datapack exclusivo desse laboratório**, fora dos recursos do Core. Não foi aplicado aos saves existentes, laboratórios habituais ou worldgen. O projeto original e seu blueprint permanecem como histórico da proposta. Este recorte serve para avaliar circulação e mecanismos antes de criar uma infraestrutura definitiva de dungeons no Core.

### Fluxo disponível

1. Chegar pelo caminho ao sul e pisar na placa de início do pátio.
2. Entrar nas alas em qualquer ordem; cada uma cria seu encontro finito uma única vez.
3. Correntes: acionar **um elo → dois elos → três elos**. Runas: **Sol → Chama → Olho**. Inscrições e nomes dão as pistas, sem depender só de cores.
4. Um erro reinicia somente a sequência; não provoca dano ou novos inimigos. Debounce compartilhado evita múltiplas entradas na mesma checagem.
5. Cada relicário exige **mecanismo resolvido e guardas mortos**. Pisar na placa interna restaura o selo daquela ala.
6. Ambos os selos restaurados abrem o santuário. Luz e Peso continuam íntegros desde o início; não simulamos quatro puzzles concluídos.
7. Placa da arena confirma a criação do **Avatar provisório do Vigia**, usando o Wroughtnaut nativo do Mowzie’s Mobs. Modelo, autoria e combate continuam sendo desse mod.
8. Placa de saída do pátio retorna ao caminho externo e conserva o progresso. Não há transição dimensional neste laboratório plano.

Guardas: três na ala das Correntes, quatro na das Runas; chefe único depois. Máximo normal de oito inimigos por execução. A exploração não depende de salto obrigatório difícil.

## Estado e limites técnicos

Progresso compartilhado do mundo em scoreboard `drkfort`; criaturas persistentes com tags próprias e portas modificadas apenas em transições. O marcador de laboratório habilita a atualização a cada cinco ticks somente quando há jogador na área. Nenhum chunk é forçado permanentemente; o servidor de construção removeu seus tickets antes de salvar.

As mortes usam um recibo técnico adicional no loot nativo. Ele é consumido pelo controlador durante a checagem, preservando as tabelas originais de loot e contabilizando corretamente stacks agrupados. Ausência/descarregamento de uma criatura não produz recibo e não concede vitória. O laboratório mantém `doMobLoot=true`. Sistemas externos que suprimam inteiramente o loot podem bloquear o progresso: testar antes de produção. Não tratar este mecanismo de protótipo como garantia transacional contra queda abrupta ou trapaça administrativa.

Primeira tentativa de contar cadáveres por Health não avançou na fixture e foi substituída; os resultados falhos foram preservados em `reports/fortress-lab/first-probe-runtime.json`. Placas douradas foram corrigidas para aceitar força de sinal **1**, não exigir 15, viabilizando o acionamento solo. Não foram modificados mods externos para fazer esses testes passarem.

**Sem recompensa final de XP/itens pelo datapack.** O valor de 80 XP continua proposta de balanceamento, não aplicado. XP/loot normal dos mobs seguem Core/mods; a revisão gráfica pode usar um jogador de laboratório com 1 XP de preparação para evitar a abertura automática do kit. Não é prêmio da dungeon. Nenhum progresso de jogador real foi alterado.

O mundo de revisão abre em criativo para inspeção. Para uma futura rodada de combate, selecionar o kit pelo Hub e usar aventura/sobrevivência somente nesse save. Não há política completa contra quebra, magias, voo, teleporte, montarias, entradas tardias ou interferência externa. Uma execução compartilhada, sem isolamento de parties, reset automático ou múltiplas instâncias. Recuperação de retorno entre dimensões será necessária na futura integração; aqui a saída é no mesmo mundo plano.

## Validação executada

Servidor Forge isolado com 59 JARs de conteúdo/dependências, usando o Core 0.16.0 publicado. Sem jogadores reais conectados na bateria de comandos. Três etapas passaram, encerradas por `stop` normal com todas as dimensões salvas:

- **8 verificações de geometria:** piso, chegada, corredores, portão fechado e controles existentes.
- **8 verificações de mecanismos:** erro reinicia sequência; puzzle sozinho não abre relicário; sete mortes nativas contadas; portas condicionais; um selo mantém bloqueio; dois abrem; chefe candidato presente; sem vitória falsa.
- **5 verificações após reinício:** selos/portão persistem; guardião persiste sem declarar conclusão; placas com força 1 funcionam; selos físicos abrem passagem; mortes não são recontadas.

São **21 verificações dirigidas de servidor**, não 21 testes de gameplay humano, nem um benchmark. A morte final do Wroughtnaut e o fluxo de conclusão do chefe ainda precisam teste; presença da entidade não homologa vulnerabilidade, comportamento ou balanceamento de Epic Fight/magias.

Cliente gráfico de revisão separado em `local/fortress-review-client`, com os 84 JARs do principal por cópia, sem contas ou saves pessoais copiados. Som mudo somente nessa cópia. Launcher local usa identidade offline de laboratório, sem tokens de conta. O aviso experimental foi confirmado a pedido do usuário; captura visual tem estado próprio no relatório de evidências.

## Inspeção visual real

O cliente entrou no novo mundo. Foram capturados fachada, vista aérea, hall, Correntes, Runas e santuário com o Wroughtnaut renderizado. Usamos modo espectador e teleporte administrativo **somente na cópia de revisão** para examinar a geometria; o chefe da fotografia foi criado administrativamente. As imagens não demonstram um percurso legitimamente concluído ou balanceamento de combate.

O marcador Sol, inicialmente um girassol sobre suporte inadequado, foi substituído por um bloco luminoso estável. Um ponto de iluminação sob a inscrição central de cada ala melhorou a leitura dos controles. São três ajustes cosméticos, preservando coordenadas das alavancas, contadores e requisitos das portas. A cópia final exportada recebe esses mesmos três ajustes por função nativa e mantém o estado inicial sem participantes/chefe/progresso. As provas mecânicas anteriores não foram apresentadas como uma nova rodada de combate após esses ajustes.

Arquivos reais em `reports/fortress-lab`: `aerial-blockout.png`, `hall-four-seals.png`, `correntes-mechanism.png`, `runas-mechanism.png`, `sanctuary-inspection.png` e `entrance-facade.png`. A fachada pertence à primeira sessão, com câmera de terceira pessoa/minimapa padrão da cópia; depois foram copiados somente os configs de UI do JourneyMap, sem cartografia ou marcos, para manter a revisão alinhada ao minimapa quadrado. Nenhum config das instâncias habituais foi alterado.

O acabamento ainda é blockout: volumes externos simples, repetição de materiais, iluminação a refinar e inscrições pequenas vistas de longe. O cursor luminoso do FancyMenu aparece em algumas capturas. São limitações visíveis, não uma fortaleza artística final. O teste inicial de comandos falhou porque o save de revisão não permitia cheats; depois do fechamento normal, **um byte `allowCommands` do `level.dat` dessa cópia** foi alterado com backup e validação do nome exato. Nenhuma LAN foi publicada nem conta/instalação principal modificada.

O usuário autorizou tentar confirmar o aviso experimental na ausência dele. Os inputs desta revisão não produziram nova queda nativa observada; o aviso histórico `Invalid key 0` continuou no log. Isso não demonstra que o problema GLFW anterior esteja resolvido. O cliente foi encerrado pelo fechamento normal da janela, com salvamento conferido no log, sem encerramento forçado.

## Arquivos e retomada

- Fonte: `scripts/Build-FortressLab.py` → `testpacks/drakomanico-fortress-lab`.
- Construção/provas: `scripts/Prepare-FortressLab.py`; execução `build`, `probe`, `resume-check`, com recusa de sobrescrever fixtures já geradas.
- Construção original fechada: `local/fortress-flat-pristine/DRAKO-FORTALEZA-01`.
- Construção final exportável, com os três ajustes visuais e progresso inicial: `local/fortress-flat-runtime/DRAKO-FORTALEZA-ART-FINAL`.
- Prova alterada pelos testes: `local/fortress-flat-runtime/DRAKO-FORTALEZA-PROBE-02`, separada da revisão.
- Cliente de revisão: `local/fortress-review-client/saves/DRAKO-FORTALEZA-01`.
- Resultados: `reports/fortress-lab/{build,probe,resume-check}-runtime.json`.

Não executar `drakofort:build` dentro de outro mundo: é uma função de autoria que constrói no intervalo fixo da planta. O datapack não a executa automaticamente. Para recomeçar, criar outra cópia descartável fechada a partir da construção original; não restaurar saves pessoais nem reconstruir em cima de jogadores.

Próximo aceite: imagens reais e circulação interna, percurso solo e LAN, morte/saída/reentrada, chefe com armas/magia e loot de conclusão. Só depois da aprovação aplicar ao modpack, integrar objetivos/Atlas/retorno e endurecer permissões e persistência no Core. Não apresentar este blockout como o acabamento artístico final da fortaleza monumental.
