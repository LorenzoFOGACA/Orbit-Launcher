# ADR 0003 — Lembretes locais com WorkManager

## Status
Aceita para a etapa 4.

## Contexto
O Orbit precisa lembrar o usuário de tarefas com prazo sem depender de conexão com a internet. Os lembretes precisam sobreviver ao encerramento do processo e a reinicializações do aparelho.

## Decisão
Usar WorkManager com trabalhos únicos por tarefa. O identificador do trabalho deriva do ID da tarefa, permitindo substituir um agendamento quando o prazo muda e cancelá-lo quando a tarefa é concluída ou excluída.

A camada `core:data` define a abstração `TaskReminderScheduler`. A implementação Android fica no módulo `app`, evitando que a camada de apresentação dependa diretamente do WorkManager.

As notificações usam um canal Android dedicado. Em Android 13 ou superior, a permissão `POST_NOTIFICATIONS` é solicitada de forma contextual quando o usuário salva uma tarefa com data e horário.

## Consequências
- Os lembretes funcionam localmente e sem internet.
- O WorkManager persiste e restaura trabalhos pendentes.
- O WorkManager não é um alarme de precisão exata; o sistema pode adiar a execução por otimização de bateria.
- Sem permissão de notificações, o trabalho termina sem publicar aviso; a tarefa permanece salva.
- Nesta etapa, cada lembrete pertence somente ao dispositivo local. Sincronização familiar e FCM ficam para etapas futuras.
