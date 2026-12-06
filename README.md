<div align="center">

# 🌌 DIMENSIONAL | Crônicas da Ruptura

**RPG de ação, exploração e progressão dimensional.**

![Minecraft: Java 1.20.1](https://img.shields.io/badge/Minecraft-Java%201.20.1-69479b?style=flat-square) ![Forge: 47.4.28](https://img.shields.io/badge/Forge-47.4.28-69479b?style=flat-square) ![Java: 17](https://img.shields.io/badge/Java-17-69479b?style=flat-square) ![Estado: Alpha · Beta Lab](https://img.shields.io/badge/Estado-Alpha%20%C2%B7%20Beta%20Lab-69479b?style=flat-square)

[Portfólio Drakomanico](https://github.com/Devdrakomanico) · [YouTube](https://www.youtube.com/@drakomanico) · [Instagram](https://www.instagram.com/drakomanico/)

</div>

---

## Visão do projeto

Um laboratório de desenvolvimento de RPG sobre Minecraft, combinando um núcleo autoral em Java, mods externos, configurações e datapacks.

| Camada | Responsabilidade |
| :--- | :--- |
| Drakomanico Core | Sistemas autorais, progressão e regras |
| Cliente | Interfaces, recursos visuais e efeitos |
| Servidor | Persistência e validação de regras |
| Datapacks e configurações | Conteúdo, geração e integração |
| Laboratórios | Testes e candidatos experimentais |

### Competências aplicadas

Arquitetura de software modular, Java, Forge, Gradle, integração de dependências, persistência, testes automatizados e design de sistemas de RPG.

### Estado e limites

A Alpha reúne os sistemas de RPG e viagens dimensionais descritos na documentação. O Pesadelo é candidato de laboratório, não uma versão final homologada. A distribuição deste repositório contém fontes; não é uma instância pronta para jogar. A compatibilidade completa de mods, a experiência LAN e a expansão dos sistemas dependem de validações adicionais.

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

