# Coupesmith — Laboratório de Coquetelaria Artesanal e Zero-Álcool

**Coupesmith** (`com.northfield.coupesmith`) é uma bancada de mixologia de precisão offline, calculadora de termodinâmica de coquetéis e buscador de garrafas para bar em casa, construída com Kotlin nativo e Jetpack Compose.

## Principais Recursos
- **Gráfico Ternário Interativo de Ácido · Brix · Diluição:** Mapa ao vivo de equilíbrio doce/ácido/alcoólico com medidor animado de preenchimento de taça e física de diluição por gelo baseada em técnica (Batido, Mexido, Montado, Em Lote).
- **Paridade Zero-Álcool e Verjus:** Modelagem completa de ácidos tartárico/cítrico, xaropes e botânicos a 0.0% ABV juntamente com coquetéis clássicos.
- **Buscador de Garrafas para Bar em Casa:** Livro de receitas offline com sugestões de Preparar Agora e receitas a 1 garrafa de distância.
- **Escalonador de Lotes e Freezer:** Escala receitas por porções ou rendimento de garrafa de 750 mL com cálculos exatos de água de prediluição e verificações de despejo a -18°C.
- **Compartilhamento e Atalhos do Android:** Importe receitas de texto/JSON através do menu Compartilhar do Android e vá direto para o Lab Ácido-Brix, Buscador de Bar ou Escalonador de Lotes.
- **Coupesmith Pro (Opcional):** Scanner fotográfico de prateleiras de bar com Gemini 2.5 Flash, sincronização opcional no Firestore e exportação de folhetos PDF para cardápios de bar.

## Privacidade e Arquitetura
- Calculadora central 100% offline sem anúncios ou SDKs de rastreamento.
- Zero permissões sensíveis em tempo de execução (utiliza o seletor de fotos nativo do Android sem permissões).
- Desenvolvido por **Northfield Software LTD** (`maanindersinghsidhu@gmail.com`).

## Compilação
```bash
./gradlew assembleDebug testDebugUnitTest
```
