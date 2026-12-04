# Frontend e destinos041 Implementation Plan

> **For agentic workers:** usar superpowers:executing-plans para execução nativa nesta sessão; sem subagentes para este bloco.

**Goal:** corrigir carregamento/abertura e tornar exploração/retorno claros na Alpha.
**Architecture:** conservar ações/servidor040; catálogo imutável de destinos, tela própria sem atributos sobrepostos, animações limitadas em texturas compartilhadas, adaptador inicial Forge reversível.
**Tech Stack:** Java17/Forge47.4.28, FancyMenu3.11, Drippy3.1.5, Pillow para empacotamento de frames, image_gen integrado para arte nova.
**Spec:** docs/superpowers/specs/2026-12-03-frontend-travel-design.md

## Global Constraints
- Não modificar bibliotecas/JARs de terceiros ou saves pessoais.
- Manter87mods, dados/protocolo040 e a instalação única alfa/DIMENSIONAL.
- Não gerar mundos novos por nível sem esclarecer escopo; perguntar não interrompe correções independentes.
- Não atualizar arquivos ativos enquanto Minecraft estiver aberto; não automatizar inputs de SO.
- Progresso deve continuar real, nunca baseado em duração artificial.

## Review Focus
- Retorno não depende da categoria/destino selecionado: teste por dimensão real.
- Mundo desconhecido/Nether/End não oferece comando de retorno sem diário conhecido: teste política.
- EscalaGUI2/3/4: layout proporcional e botões sem colisão, conferir projeção.
- Primeiro reload com shaders/recursos ainda indisponíveis: manter renderizador nativo e configurar animação pelo FancyMenu.
- Falha no adaptador inicial: preservar janela/progresso do Forge; registrar fallback e testar descoberta de serviço antes de abrir cliente.

### Task1 — catálogo/retorno e navegação
Files: TravelCatalog.java, WorldsGuideScreen.java, HubNavigation.java, LegacyHubScreen.java; Test TravelCatalogTest.java.
- [ ] Escrever testes de categorias e retorno para3dimensões temáticas+Carmesim, Overworld/Nether/IDdesconhecido.
- [ ] Rodar teste antes da implementação e registrar falha esperada.
- [ ] Implementar Category/Entry, entries(Category), returnCommand(String), localName(String).
- [ ] Tela usa categorias verticais e imagens; retorno fora da seleção; nenhuma reutilização da sidebar de atributos.
- [ ] Rodar testes e build completo; validar mensagens/rotas antigas no servidor.

### Task2 — arte, animação e menu
Files: assets/branding/frontend-travel-041; scripts/Prepare-FrontendTravel041.py; FrontEndTheme.java; TitleMenuLayout.java; config FancyMenu na cópia041.
- [ ] Preservar mestres e proveniência; empacotar frames/PNGs e GIFs com dimensões/bytes limitados.
- [ ] Substituir somente intro/layout de loading/menu na cópia; configurar mesma proporção na janela.
- [ ] Renderizar portal animado pelo componente FancyMenu já disponível, sem depender de resourcesReady após TitleScreen.
- [ ] Layout de título usa ações nativas e não sobrepõe controles; verificar tamanhos e duas escalas.

### Task3 — estágio inicial Forge
Files: devkit/early-display041; scripts/Build-EarlyDisplay041.py; launcher041.
- [ ] Confirmar SPI/interfaces/classes da versão local; ensaio de descoberta do serviço sem GLFW.
- [ ] Adapter sobre DisplayWindow conserva contexto/progresso/eventos; fundo e sequência leves, sem janela extra.
- [ ] Testar bootstrap em cópia isolada somente quando não houver outro Minecraft; capturas read-only.
- [ ] Se incompatível, manter fallback Forge escuro e relatar exatamente a fase pendente.

### Task4 — promoção e entrega
- [ ] Mesma versão final validada;97JUnitanteriores+novos, retorno/registro nativo, manifest dos arquivos alterados.
- [ ] Backup040 e saves fechados; atualizar o iniciador e pacote integrado de forma reversível.
- [ ] Screenshots reais quando disponíveis, conceitos separados; atualizar AGENTS/checklist e entregar pendências sem alegar FPS/LAN.
