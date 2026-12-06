# Galinha Imortal (Fabric, Minecraft Java 1.21.11)

## Comandos
| Comando | O que faz |
|---|---|
| `/galinha invocar` | Cria a galinha perto de você (se já existir, a antiga some e vem uma nova) e **todos os jogadores** recebem uma Bússola da Galinha. |
| `/galinha nome <nome>` | Muda o nome. Sempre verde e com a fonte `minecraft:uniform`. |

Por padrão qualquer jogador pode usar. Para restringir a operadores, descomente a linha `.requires(...)` em `GalinhaCommand.java`.

## Como funciona no jogo
- **Imortal:** todo dano e toda morte são bloqueados (queda, fogo, afogamento, vazio, `/kill`, jogador no criativo). Se mesmo assim ela sumir (chunk descarregado, outra dimensão), é recriada perto de um jogador em 5 s.
- **Passeio:** anda ao acaso como uma galinha comum, num raio de ~10 blocos do jogador mais próximo. Passou de 14 blocos, ela vem até você; passou de 40, é teleportada para perto.
- **Bússola:** aponta sempre para a galinha (se você estiver em outra dimensão ela gira, como qualquer bússola de lodestone).
- **Pegar:** botão direito na galinha com a mão vazia. Ela fica nos seus braços, à frente do peito, e seus braços ficam esticados com as palmas para cima.
- **Arremessar:** botão esquerdo ou direito com ela nos braços. Cai a uns 5 a 6 blocos em terreno plano (calibrado por simulação da física da galinha).
- **Planar:** com a galinha nos braços, aperte ESPAÇO duas vezes no ar. Queda lenta e leve impulso para onde você olha, sem dano de queda. Termina ao tocar o chão, entrar na água, subir escada, arremessar a galinha etc.
- Enquanto carrega a galinha, os cliques não quebram nem colocam blocos (são usados para arremessar).

## Instalar (para jogar)
O mod precisa estar no **cliente e no servidor** (a pose dos braços, a posição da galinha e o duplo espaço rodam no cliente).
Precisa do Fabric Loader 0.18+ e do Fabric API para 1.21.11.

## Compilar
O Modrinth só aceita o mod já compilado (um arquivo `.jar`), não o código-fonte. Duas formas de gerar o `.jar`:

**A) No seu computador** (precisa de Java 21; o Gradle já vem junto, no `gradlew`):

    ./gradlew build          # Windows: gradlew.bat build
    ./gradlew runClient      # opcional: abre o jogo para testar

O arquivo que você quer fica em `build/libs/galinha-imortal-1.0.0.jar`.
Ignore o `galinha-imortal-1.0.0-sources.jar` (é só o código-fonte).
A primeira compilação demora alguns minutos porque baixa o Minecraft e o Fabric.

**B) Sem instalar nada (GitHub):** crie um repositório no GitHub, envie o **conteúdo** desta pasta para a raiz dele
(a pasta `.github` precisa ficar na raiz) e abra a aba **Actions**. Quando a execução `build` ficar verde,
baixe o artefato `galinha-imortal` (é um .zip com o .jar dentro).

## Publicar no Modrinth
1. Crie o projeto em modrinth.com (tipo **Mod**). Em *Environment*, marque cliente **e** servidor como obrigatórios.
2. Escolha a licença (o `fabric.mod.json` diz MIT; mantenha igual ou mude os dois).
3. Em *Versions* → *Create a version*, envie o `galinha-imortal-1.0.0.jar` (o principal, sem `-sources`).
4. Preencha: número da versão `1.0.0`, loader **Fabric**, versão do jogo **1.21.11**.
5. Dependência: **Fabric API** (obrigatória). O Modrinth costuma detectá-la sozinho a partir do `fabric.mod.json`.
6. Para lançar uma versão nova, aumente `mod_version` no `gradle.properties` e compile de novo.

## Ajustes
Tudo que é numérico está em `CarryConfig.java`: posição e altura da galinha nos braços, inclinação e giro dos braços, força do arremesso, janela do duplo espaço, velocidade do planeio, raio de passeio. Se as palmas aparecerem viradas para baixo, inverta o sinal de `ARM_ROLL`.

## Fonte do nome
`minecraft:uniform` já vem no jogo. Para uma fonte própria (.ttf), coloque o arquivo em `assets/galinhaimortal/font/`, crie `font/galinha.json` com um provider `ttf` e troque `GalinhaStyle.FONT` por `galinhaimortal:galinha`.

## Estrutura
- `GalinhaManager`: a galinha (imortalidade, seguir jogador, bússolas)
- `CarryHandler`: pegar, arremessar, planar (servidor)
- `client/GalinhaClient`: detecta duplo espaço e cliques, aplica o planeio
- `mixin/EntityMixin`: coloca a galinha nos braços em vez de na cabeça
- `mixin/client/*`: pose dos braços (render state do jogador + modelo humanoide)
