# Black Clover Mod — Minecraft 1.20.1 (Forge 47.x)

Mod de fã inspirado em Black Clover: grimórios com magias, sistema de mana, espadas demoníacas da antimagia, a Torre do Grimório e minério de mana.

## Como compilar

1. Instale o **JDK 17** (ex.: Temurin 17).
2. Abra um terminal nesta pasta e rode:
   - Windows: `gradlew.bat build`
   - Linux/Mac: `./gradlew build`
3. O mod pronto fica em `build/libs/blackclovermod-1.20.1-1.0.0.jar`.
4. Copie o `.jar` para a pasta `mods` do Minecraft com **Forge 1.20.1** instalado.

Para testar direto no ambiente de desenvolvimento: `gradlew runClient`.
(A primeira compilação baixa o Minecraft e o Forge, então demora alguns minutos.)

## Como jogar

1. Minere **Minério de Mana** (abaixo do nível Y 48, picareta de ferro+) → dropa **Cristais de Mana**.
2. Faça um **Grimório em Branco** (livro + 4 cristais) e uma **Torre do Grimório**.
3. Clique na Torre com o Grimório em Branco: **um grimório escolhe você** (aleatório; Antimagia de 5 folhas é a mais rara, 4%).
4. Com o grimório na mão: **clique direito** lança a magia, **Shift + clique direito** troca de magia.
5. A barra de mana aparece ao lado da hotbar. Mana regenera sozinha e **o máximo cresce conforme você usa magia** (treino), até 1000.

## Grimórios e magias

| Grimório | Folhas | Magias |
|---|---|---|
| Fogo | 3 | Bola de Fogo · Leão Flamejante (explode) · Coroa Solar (anel de chamas) |
| Vento | 4 | Lâmina de Vento · Tornado Tempestuoso · Voo do Vento |
| Água | 3 | Rugido do Dragão Marinho · Bolha Protetora · Água Curativa (cura aliados) |
| Raio | 3 | Passo Relâmpago (teleporte curto) · Lança do Trovão (raio na mira) · Punhos do Trovão |
| Espacial | 3 | Portal Espacial (até 64 blocos) · Distorção Espacial (teleporta monstros) · Bolso Espacial (baú do End) |
| Trevas | 3 | Corte Dimensional (atravessa blocos) · Manto das Trevas · Vazio Negro |
| Antimagia | 5 | Corte Antimagia · Forma Negra · Meteorito Negro — **não usa mana, gasta fome** |

Antimagia remove efeitos positivos dos inimigos e dá dano extra em criaturas mágicas (bruxas, blazes, evocadores, vex, endermen, ghasts, shulkers, Wither, Dragão).

## Espadas

| Espada | Dano | Passiva | Clique direito |
|---|---|---|---|
| Matadora de Demônios | 12 | anula buffs do alvo, +6 contra criaturas mágicas | Corte Antimagia à distância |
| Habitante de Demônios | 8 (rápida) | anula buffs | investida cortante |
| Destruidora de Demônios | 9 | fraqueza + lentidão no alvo | purifica e cura você |
| Katana do Capitão | 9 | escuridão no alvo | Corte Dimensional |

## Outros

- **Poção de Mana**: recupera 50% da mana.
- **Manto dos Touros Negros** (peitoral): boa proteção e **dobra a regeneração de mana**.

## Receitas (C = Cristal de Mana)

- Grimório em Branco: ` C / CLC / C ` (L = livro)
- Torre do Grimório: `CCC / _A_ / PPP` (A = atril, P = tijolos de pedra)
- Matadora: `OCO / OCO / _N_` (O = obsidiana, N = lingote de netherite)
- Habitante: `_C_ / _O_ / _S_` (S = fragmento de netherite)
- Destruidora: `CSC / _O_ / _O_`
- Katana: `__C / _K_ / G__` (K = bloco de carvão, G = graveto)
- Manto: `L_L / LCL / LLL` (L = lã preta)
- Poção de Mana (sem forma): frasco de vidro + 2 cristais + lápis-lazúli

## Estrutura do código

- `magic/Spells.java`: todas as magias (fácil de ajustar dano, custo e recarga)
- `item/GrimoireAttribute.java`: quais magias cada grimório tem e a chance de cada um na Torre
- `mana/`: capability de mana, regeneração e sincronização
- `client/ClientSetup.java`: HUD de mana e renderização dos projéteis

Projeto de fã, sem afiliação com Yūki Tabata, Shueisha ou Studio Pierrot.
