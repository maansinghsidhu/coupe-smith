# Política de Privacidade — Coupesmith

**Última atualização:** 28 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Pacote:** `com.northfield.coupesmith`

## 1. Privacidade Local Primeiro
O Coupesmith funciona 100% offline para o equilíbrio de coquetéis, correspondência de garrafas de bar em casa, dimensionamento de lotes e cálculos de super-suco. Todas as receitas, especificações personalizadas e inventário de garrafas são armazenados localmente no seu dispositivo usando Android Room e DataStore. O Coupesmith não contém **nenhum SDK de publicidade de terceiros** ou **rastreadores de análise de comportamento**.

## 2. Sincronização Opcional na Nuvem e Scanner de Prateleira IA (Pro)
- **Login com Google e Sincronização no Cloud Firestore (Opcional):** Apenas ativado se você optar por fazer login na Central de Sincronização e IA. Seu inventário de bar e receitas personalizadas são armazenados no seu espaço de trabalho do Firestore isolado (`fleet-04-maani` / `coupe-smith`) exclusivamente para sincronização entre seus dispositivos.
- **Scanner Fotográfico de Prateleira por IA (Opcional):** Quando você seleciona uma foto de prateleira através do seletor de fotos do Android (sem permissões) e aciona uma análise, a imagem selecionada é transmitida com segurança para o Firebase AI Logic (`gemini-2.5-flash`) exclusivamente para identificar garrafas e retornar receitas estruturadas de coquetéis. As imagens não são armazenadas permanentemente pelo Coupesmith.
- **Faturamento do Google Play:** Assinaturas e desbloqueios vitalícios são processados diretamente pelo Google Play. O Coupesmith nunca acessa ou armazena os dados do seu cartão de pagamento.

## 3. Permissões
O Coupesmith solicita zero permissões sensíveis em tempo de execução (sem acesso a câmera, contatos ou localização).

## 4. Exclusão de Dados e Contato
Você pode sair da conta e apagar os dados locais do aplicativo a qualquer momento nas Configurações do Android, ou solicitar a exclusão dos registros em nuvem sincronizados enviando um e-mail para `maanindersinghsidhu@gmail.com`.
