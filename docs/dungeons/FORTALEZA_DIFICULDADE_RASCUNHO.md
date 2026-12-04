# Fortaleza — seleção de dificuldade, rascunho Alpha

Atualização02/12/2026: este documento registra o rascunho histórico. A integração de seleção/encontros/recompensa no laboratório plano está descrita em [FORTALEZA_CONSOLIDACAO_036.md](FORTALEZA_CONSOLIDACAO_036.md). O resolvedor físico de região e a instância dimensional completa continuam pendentes.

30/11/2026. Escopo autorizado: começar o rascunho enquanto o usuário e a Luna preparam o visual. **Proposta calculável de regras; ainda não é seletor dentro do Minecraft.** Core, datapacks de laboratório e seus mundos permanecem como estavam na Lab0.2.

## Recorte jogável proposto

| Regra | Normal | Difícil |
|---|---|---|
| Base | Dificuldade do local encontrado | Mesma região, desafio adicional |
| Nível recomendado | Nível base regional | Base +5, limitado a100 |
| Correntes | 2 husks e1 esqueleto | 3 husks e1 esqueleto |
| Runas | 2 husks e2 esqueletos | 3 husks e2 esqueletos |
| Total de guardas | 7 | 9 |
| Vida dos guardas | Baseline | Baseline ×1,15 |
| Dano dos guardas | Baseline | Baseline ×1,10 |
| Boss | 1 Wroughtnaut provisório | Mesmo boss; ajuste próprio pendente |
| XP de conclusão | 80 | 100, proposto |

Todos os valores de Difícil são provisórios de balanceamento. Nenhum modificador foi aplicado ao jogo nesta etapa; Normal continua sendo o laboratório atual. O prêmio100XP não está ativo. Os multiplicadores descrevem o ajuste relativo ao baseline que o adaptador regional fornecer, sem prometer conversão universal de nível em dano/vida. Não escalar automaticamente velocidade, alcance, animações, hitboxes ou dano do boss.

O número recomendado de participantes é1–4. No primeiro recorte a quantidade de jogadores não multiplica criaturas nem aumenta o prêmio individual. Há no máximo cinco guardas por ala e um boss no santuário; sem geração infinita. A contagem total não implica que todos sejam simulados ao mesmo tempo: conservar a ativação atual das alas por presença e não adicionar tickets permanentes.

No nível base100 o Difícil continua recomendado100, com seus modificadores explícitos; não anunciar nível105. Recompensa continua usando o recibo de expedição do ProfileStore, sem uma segunda concessão ao recalcular dificuldade ou reconectar.

## Região e distância

`config/world-nuclei.rules.json` continua sendo candidato de classificação, não resolvedor de regiões físicas. Não usar o filtro do Atlas como nível automático, nem transformar o nível do primeiro jogador em dificuldade do local.

Na futura integração, o servidor resolverá dimensão e posição da entrada original, usando origem regional persistida por mundo e regras versionadas. A mesma entrada mantém sua base para todos os jogadores. A posição dentro da cópia instanciada não recalcula distância. Os limiares de distância ainda precisam ser definidos e testados; este rascunho **não inventa anéis em blocos**.

Região desconhecida deve produzir aviso/indisponibilidade para confirmação; não escolher silenciosamente o NúcleoI. Para testar o cálculo agora, a prévia utiliza explicitamente o identificador `lab-manual-nucleo-IV` e nível45: Normal45 / Difícil50. Isso é fixture de autoria, não medição do mundo ou distribuição já implementada.

## Tela a receber as artes

Antes de iniciar: nome da Fortaleza, região de origem, dificuldade base, cartões Normal/Difícil, nível recomendado, quantidade de guardas e boss, modificadores, prêmio de conclusão e lista de participantes. Usar ícones/cores e texto; a dificuldade não pode depender somente da cor. A revisão pode reutilizar painéis, tooltips e confirmação do Hub.

Estados: disponível, selecionado, região não resolvida, grupo inválido e expedição iniciada. Mostrar quando o prêmio maior é apenas proposta no protótipo. Não exibir Pesadelo como opção funcional neste Alpha.

Ao confirmar, o servidor valida o grupo e congela modo, região/base, nível recomendado, versão das regras, composição dos encontros e prêmio junto da identidade da expedição. Mudança de modo ou grupo invalida a confirmação anterior. Depois do início não permitir trocar para Difícil antes de resgatar o prêmio. A aceitação de cada participante e a interface de grupo ainda precisam implementação; `DraftSelection` é apenas uma simulação local dessa trava.

## O que já existe neste rascunho

- Política modular: `config/fortress-difficulty.draft.json`, marcada `authoring-draft-not-runtime`.
- Planejador: `devkit/dungeons/difficulty_draft.py`. Valida o recorte, calcula encontros/portas, limita nível e devolve um snapshot separado da política original.
- `DraftSelection` rejeita alteração do snapshot após congelar e devolve cópias, para que editar a prévia não altere uma escolha já congelada. Não é mecanismo de rede, permissão ou persistência do Core.
- `scripts/Preview-FortressDifficulty.py` gera `reports/fortress-difficulty-draft/preview.json` e resultado de oito testes. A prévia é regenerável sem abrir jogo ou alterar save.
- Testes: baseline atual, reforços e metas de mortes4/5, limite de nível, grupo inválido, grupo sem multiplicação de spawn/XP, snapshot fixo, limites de força/quantidade e identificação de revisão da política.

## Próxima integração, em ordem

1. Adaptar a preparação do laboratório para mostrar e confirmar Normal/Difícil com a biblioteca de UI atual; arte nova poderá substituir os componentes sem mudar as regras.
2. Persistir o snapshot no registro da expedição, com leitura compatível das sessões antigas: Lab0.2 permanece Normal/80XP. Nunca reinterpretar uma sessão anterior como Difícil.
3. Acrescentar os dois reforços e aplicar atributos uma única vez no spawn. Guardar o baseline/modificadores próprios; não multiplicar novamente ao recarregar chunks ou reiniciar. Preservar loot, AI e dados dos mods.
4. Substituir as metas fixas3/4 das portas por metas do snapshot3/4 ou4/5. Usar somente mortes atribuídas aos inimigos daquela expedição; testar para evitar porta impossível ou abertura precoce.
5. Integrar o prêmio80/100 ao mesmo recibo central, a partir do snapshot do servidor. Cliente, botão ou scoreboard alterado não definem o valor.
6. Validar Normal e Difícil solo e LAN, saída/reconexão/reinício, guardião com armas/magia e desempenho antes de publicar.
7. Conectar o resolvedor regional quando houver regras físicas reais. Separação entre grupos e múltiplas cópias independentes continuam etapa de instanciamento, não recurso entregue por este rascunho.

Sem novo benchmark, captura ou promessa de FPS nesta etapa. O próximo teste em jogo deverá comprovar que as quantidades e os modificadores realmente aplicados correspondem à prévia.
