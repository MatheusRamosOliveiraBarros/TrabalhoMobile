# App de Hidratação

Aplicativo Android que ajuda a acompanhar o consumo diário de água. Trabalho A3 de desenvolvimento mobile, na UNISUL.

## Funcionalidades

- **Meta diária personalizada**, calculada pelo peso informado no perfil (35 ml por kg)
- **Registro rápido** de 100, 200, 300 ou 500 ml, ou de um valor livre, com opção de desfazer
- **Progresso do dia** em percentual, com navegação entre datas
- **Plano de hidratação** que distribui a meta entre a hora de início e a de fim do seu dia

## Tecnologias

Kotlin, Android SDK (mínimo 24, alvo 36), View Binding, Navigation Component, Material Design e SharedPreferences.

## Como executar

1. Clone o repositório:
   `git clone https://github.com/MatheusRamosOliveiraBarros/TrabalhoMobile.git`
2. Abra a pasta no Android Studio e aguarde a sincronização do Gradle.
3. Execute em um emulador ou aparelho com Android 7.0 ou superior.

## Limitações e próximos passos

- A tela de login é demonstrativa, sem autenticação.
- O histórico usa dados de exemplo. O consumo registrado ainda não é salvo ao fechar o app.
- Próximos passos: salvar o consumo em banco local (Room) e enviar lembretes.

A meta é uma estimativa geral e não substitui orientação de saúde.
