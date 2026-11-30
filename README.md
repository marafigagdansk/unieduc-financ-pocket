# Finanças Simples — Pocket (Aplicativo Android em Java)

Aplicativo Android nativo desenvolvido em **Java** para controle financeiro pessoal, baseado na prototipagem **Finanças Simples - Mobile** (Stitch) e integrado em tempo real à mesma API REST **Spring Boot + MySQL** da aplicação web (`educ-financ`), atendendo aos requisitos da **Atividade Avaliativa A3 (UNICURITIBA)**.

## Tecnologias Utilizadas

- **Java 11** (Android nativo, sem Kotlin)
- **AndroidX & Material Design 3** (`AppCompat`, `MaterialCardView`, `RecyclerView`, `SwipeRefreshLayout`)
- **Retrofit 2 + Gson + OkHttp** (consumo HTTP REST da API Spring Boot)
- **Custom View (`DonutChartView`)** em `Canvas` para o gráfico de gastos por categoria

---

## Funcionalidades Implementadas (CRUD Completo)

- **Dashboard / Painel de Resumo**: Saldo Líquido Atual (com botão para ocultar/exibir), Total de Entradas e Total de Gastos sincronizados com a API.
- **Consulta e Listagem (`GET /api/transactions`)**: Histórico ordenado por data decrescente, com busca por descrição/categoria, filtros (*Todas*, *Entradas*, *Gastos*) e *Pull-to-Refresh*.
- **Visualização Detalhada (`GET /api/transactions/{id}`)**: Ao tocar em qualquer lançamento, exibe os detalhes individuais com acesso rápido a edição e exclusão.
- **Cadastro / Lançamento Rápido (`POST /api/transactions`)**: Alternância entre *Despesa* e *Entrada*, validação de valor e descrição, seleção de categoria e seletor de data (`DatePickerDialog`).
- **Edição (`PUT /api/transactions/{id}`)**: Diálogo completo para atualizar tipo, valor, descrição, categoria e data.
- **Exclusão (`DELETE /api/transactions/{id}`)**: Remoção com diálogo de confirmação prévia.
- **Gráfico de Gastos por Categoria**: Distribuição proporcional em gráfico Donut e grid de categorias com valores e percentuais.
- **Feedback e Tratamento de Erros**: Mensagens via `Snackbar`, diálogo de confirmação e banner de indisponibilidade da API com botão **Reconectar**.
- **Configuração da URL da API (Ajustes)**: Permite alterar o endereço da API Spring Boot diretamente pelo app (Emulador ou Dispositivo Físico) e restaurar dados de exemplo (`POST /api/transactions/reset`).

---

## Como Executar o Projeto

### Pré-requisitos
- **Android Studio** (Jellyfish / Koala ou superior) com **Android SDK 34** e **JDK 11+**.
- API **Finanças Simples (Spring Boot + MySQL)** em execução (porta padrão `8080`).

### Passo a Passo
1. Abra a pasta `unieduc-financ-pocket` no **Android Studio** (`File > Open`).
2. Aguarde o **Gradle Sync** baixar as dependências automaticamente.
3. Certifique-se de que a API Spring Boot esteja rodando em `http://localhost:8080/api/transactions`.
4. Execute o aplicativo em um **Emulador Android** (API 24+):
   - Por padrão, o app aponta para `http://10.0.2.2:8080/api/transactions/` (endereço que o emulador Android usa para acessar o `localhost` do computador).
5. Caso execute em um **dispositivo físico** na mesma rede Wi-Fi:
   - Toque em **Ajustes** (ícone no topo ou na barra inferior) e informe o IP local do seu computador, por exemplo:
     ```
     http://192.168.1.100:8080/api/transactions/
     ```
   - Toque em **Salvar e Conectar**.
