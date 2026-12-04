# DIMENSIONAL — Crônicas da Ruptura

RPG de ação e exploração feito sobre Minecraft Java 1.20.1 com Forge 47.4.28. O projeto reúne dimensões temáticas, dungeons, progressão de equipamentos, companheiros e uma interface autoral.

## Conteúdo do repositório

- [Core](mods/drakomanico-core) com código Java, recursos visuais e testes.
- [Datapacks](datapacks) e [pacotes de laboratório](testpacks) para geração, encontros e provas de integração.
- [Ilustrações do Pesadelo](assets/branding/nightmare-destino), [arquitetura](docs/ARCHITECTURE.md), [visão criativa](docs/DRAKOMANICO_MASTER_VISION.md) e [roadmap](docs/ROADMAP.md).

![Vila Vigiada, arte conceitual do Pesadelo](assets/branding/nightmare-destino/nightmare-vila-vigiada-512x288.png)

## Estado atual

A Alpha reúne os sistemas de RPG, exploração e viagens dimensionais. O Pesadelo está em laboratório do Beta. O cartão da Vila Vigiada, o aviso da Luna e a Pedra de Retorno fazem parte desse candidato.

## Desenvolvimento

Use Java 17 e Gradle 8.8. As dependências externas de compilação estão declaradas no [build do Core](mods/drakomanico-core/build.gradle). Obtenha as versões indicadas pelos canais oficiais e coloque-as nos caminhos locais do build. A partir de `mods/drakomanico-core`, execute:

```powershell
gradle test build -PdrakoVersion=0.51.0-beta-lab.3
```

Esta publicação contém as fontes do projeto. O perfil jogável requer os mods externos, configurações da instância e um mundo preparado separadamente. O Core é identificado como **All Rights Reserved**. As fontes tipográficas trazem suas próprias licenças na pasta de recursos.

