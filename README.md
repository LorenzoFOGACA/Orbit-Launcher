# Orbit Launcher

Launcher Android nativo, minimalista, com foco em organização de horários e tarefas individuais e familiares.

**Stack:** Kotlin, Jetpack Compose, Material 3, Hilt. Planejados: Room, Firebase (Auth, Firestore, FCM), WorkManager.

## Status

| Etapa | Descrição | Situação |
|---|---|---|
| 1 | Base do projeto, módulos, tema claro/escuro, CI | Entregue |
| 2 | Launcher: gaveta, pesquisa, favoritos, launcher padrão | **Entregue (aguardando build na CI)** |
| 3 | Tarefas locais com Room | Implementada no código; build/testes ainda precisam ser executados na CI |
| 4 | Notificações locais com WorkManager | Implementada no código; build/testes ainda precisam ser executados na CI |
| 5 | Autenticação | Pendente |
| 6 | Famílias, convites, regras de segurança | Pendente |
| 7 | Sincronização e conflitos | Pendente |
| 8 | FCM | Pendente |
| 9 | Testes e acabamento | Pendente |

O app já é um launcher: tela inicial com relógio, data e favoritos; gaveta de apps com busca; e pedido para se tornar a
tela inicial padrão. A etapa 3 adiciona tarefas locais com Room, criação/edição/exclusão, conclusão, prioridade e prazo.
A etapa 4 adiciona lembretes locais para tarefas pendentes com data e horário, usando WorkManager e notificações Android.
Ainda não há contas ou sincronização entre dispositivos (etapas seguintes).

### Como testar a etapa 2 no aparelho

1. Instale o APK e abra o **Orbit Launcher**. Toque em **Definir** no aviso (ou pressione Home e escolha o Orbit).
2. Deslize para cima (ou toque em **Todos os apps**) para abrir a gaveta; digite para buscar.
3. Mantenha pressionado um app para **Adicionar aos favoritos**, e confira na tela inicial.
4. Instale/desinstale um app com a gaveta aberta: a lista deve atualizar sozinha.
5. Para voltar ao launcher anterior: Ajustes do Android > Apps > Apps padrão > App de tela inicial.

## Módulos

- `app`: Activity, Hilt, composição final, registro como launcher padrão.
- `core:common` (Kotlin puro): utilitários sem dependência de Android (`TimeSource`).
- `core:model`: tipos compartilhados (`AppEntry`, `AppIconLoader`).
- `core:data`: repositórios (apps instalados, favoritos), abertura de apps, ícones.
- `core:designsystem`: tema Material 3 (cores, tipografia, formas, espaçamento).
- `core:ui`: componentes de app (ícone, linha de app com menu).
- `feature:home`: tela inicial (relógio, data, favoritos).
- `feature:drawer`: gaveta de apps e busca.

## Compilar

Pela CI (recomendado): envie o projeto ao GitHub. O workflow `.github/workflows/android.yml` roda os testes,
gera o APK de debug e o publica como artefato `orbit-debug-apk` na aba **Actions** do repositório.

Localmente (Android Studio, JDK 17): abra a pasta, sincronize o Gradle e rode o módulo `app`.
Este repositório ainda não inclui o Gradle Wrapper; a CI usa o Gradle 8.10.2 instalado pelo próprio workflow.

## Etapa 3 — tarefas locais\n\n- O Room armazena tarefas no arquivo `orbit.db` do aplicativo.\n- `dueAtEpochMillis` representa um instante Unix em milissegundos; a apresentação usa o fuso local do aparelho.\n- Prioridades persistidas: `LOW`, `NORMAL`, `HIGH`, `URGENT`.\n- A conclusão é armazenada separadamente da exclusão.\n- Não há sincronização entre dispositivos nesta etapa.\n\n## Decisões arquiteturais

Veja `docs/adr/`.


## Etapa 4 — lembretes locais

- Ao salvar uma tarefa com data e horário futuros, o Orbit agenda um lembrete local.
- Alterar o prazo substitui o lembrete anterior; concluir ou excluir a tarefa cancela o agendamento.
- Reabrir uma tarefa pendente agenda novamente o lembrete, se o prazo ainda estiver no futuro.
- O agendamento é persistido pelo WorkManager e funciona sem internet.
- No Android 13 ou superior, o app solicita a permissão de notificações quando o usuário salva uma tarefa com prazo.
- Se a permissão for negada, a tarefa continua salva, mas o Android não exibirá o lembrete. A permissão pode ser habilitada nas configurações do app.
- O WorkManager fornece execução confiável, porém **não garante disparo no segundo exato**; o Android pode adiar a notificação por economia de bateria e otimizações do sistema.
- Os lembretes são locais e só existem no aparelho em que a tarefa foi criada. A sincronização familiar será implementada nas etapas posteriores.

### Como testar os lembretes

1. Instale a versão atualizada e abra o Orbit.
2. Crie uma tarefa com data e horário alguns minutos à frente.
3. Conceda a permissão de notificações quando o Android solicitar.
4. Deixe o aparelho bloqueado e aguarde o horário.
5. Edite a tarefa para outro horário e confirme que o lembrete antigo não aparece.
6. Conclua ou exclua uma tarefa agendada e confirme que o lembrete foi cancelado.

Observação: o Android pode atrasar a entrega do WorkManager; para o primeiro teste, escolha um prazo com alguns minutos de folga.
