# Alien X Mod (Minecraft Java 1.21.1 — NeoForge)

Este ZIP contém todo o código-fonte Java 21, metadados NeoForge 1.21.1, receitas,
arquivos de idioma (`pt_br` / `en_us`) e **todas as 7 texturas PNG já geradas**.

## Opção 1: Compilar online via GitHub Actions (sem instalar Java 21 no PC)
1. Crie um repositório gratuito no GitHub.
2. Extraia este ZIP e envie todo o conteúdo (incluindo a pasta oculta `.github/workflows/build.yml`) para a branch `main`.
3. Abra a aba **Actions** no repositório, aguarde ~2 minutos e baixe o artefato `alienxmod-1.21.1-neoforge-jar`.
4. Extraia o `.jar` e coloque na pasta `.minecraft/mods` com NeoForge 1.21.1 instalado.

## Opção 2: Compilar localmente no PC
Requisitos: **JDK 21** e **Gradle 8.12+** (ou IntelliJ IDEA, que baixa ambos automaticamente).
```bash
# Se tiver Gradle instalado:
gradle runClient   # Testa direto no Minecraft de desenvolvimento
gradle build       # Gera build/libs/alienxmod-1.0.0.jar
```
(Opcional: se quiser os arquivos `gradlew`/`gradlew.bat`, basta rodar `gradle wrapper` uma vez dentro da pasta do projeto.)

## Checklist rápido de testes in-game
1. Pegue o **Núcleo Celestial** na aba criativa *Alien X* (ou craft com Estrela do Nether, Fragmentos de Eco, Netherite e Olhos do Ender).
2. Comando de debug (OP 2): `/alienx transform`, `/alienx unlock`, `/alienx revert`, `/alienx reset`, `/alienx status`.
3. Teste as 3 rodadas de consenso com Serena e Bellicus.
4. Após obter Controle Pleno, teste:
   - `R` — Vórtice Galáctico (puxa mobs sem quebrar blocos)
   - `G` — Telecinese Cósmica (aperta para segurar, aperta de novo para arremessar)
   - `V` — Reconstrução Temporal (quebre blocos ou exploda TNT e restaure!)
   - `C` — Duplicação Cósmica (invoca clones com **olhos brancos**)
   - `X` — Ruptura Dimensional (teleporte curto + corte cósmico)
5. Pressione `F5` para conferir os 3 chifres, campo estelar animado, olhos verdes e emblema no peito.

## Regenerar texturas
```bash
pip install pillow
python tools/generate_alien_x_textures.py
```


## Novidades da v1.1.0
- **Imortalidade absoluta por padrão** (`absoluteImmortality = true` em `alienxmod-server.toml`): bloqueia `/kill`, Void (com resgate automático), qualquer dano, fogo, afogamento e efeitos negativos enquanto transformado.
- **Menu Radial Cósmico (`K`)**: acesso rápido com ícones PNG às 5 habilidades + **Reverter Forma** (teclas `R`, `G`, `V`, `C`, `X` continuam funcionando normalmente).
- **VFX aprimorados com todas as 20 texturas extras**: Buraco Negro Gargantua (horizonte de eventos, disco de acreção giratório, arco gravitacional, halo e faíscas), Ruptura Dimensional animada nos pontos de origem e destino, Pulso Temporal expansivo e 5 novas partículas.
- **Voo dinâmico e aura cósmica**: inclinação proporcional à velocidade, flutuação suave, aura/orbe giratório emissivo e rastro estelar.
- **HUD e tela de debate atualizados**: ícones PNG, indicador `∞ IMORTAL` e fundo estelar.
