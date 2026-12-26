# Roleta Alerta 9/17

Protótipo Android para registrar manualmente resultados de 0 a 36, simular cobertura nas regiões 17 e 9, contar dois RED consecutivos e emitir um alerta sonoro.

## Limitações
- Este protótipo exige digitação manual dos resultados.
- Não lê automaticamente a tela do Chrome.
- O número 26 está nas duas listas; por enquanto, a lógica escolhe a região 9. Essa decisão precisa ser confirmada.
- Roleta é aleatória. O histórico não prevê nem garante resultados futuros.

## Compilar
Abra o projeto no Android Studio e execute `gradle assembleDebug`, ou envie os arquivos ao GitHub mantendo a pasta `.github/workflows` para usar Actions.
