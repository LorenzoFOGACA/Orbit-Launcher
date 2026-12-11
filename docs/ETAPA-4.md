# Etapa 4 — Lembretes locais

## Implementado
- Interface `TaskReminderScheduler` na camada de dados.
- Implementação com WorkManager no módulo Android.
- Trabalho único por tarefa, substituído quando a tarefa é editada.
- Cancelamento ao concluir ou excluir.
- Novo agendamento ao reabrir uma tarefa pendente com prazo futuro.
- Canal de notificações `Lembretes de tarefas`.
- Solicitação contextual da permissão `POST_NOTIFICATIONS` no Android 13+ ao salvar uma tarefa com prazo.
- Notificação abre o Orbit Launcher.
- Documentação e instruções de teste.

## Limitações conhecidas
- WorkManager é apropriado para trabalho confiável em segundo plano, mas não garante execução no minuto/segundo exato.
- Se a permissão de notificações for negada, não há aviso visível.
- Os lembretes são locais; não são compartilhados com outros aparelhos nesta etapa.
- É necessário executar build e testes na CI antes de considerar a etapa validada.

## Teste manual
Crie uma tarefa para alguns minutos no futuro, permita notificações e aguarde. Depois teste editar o prazo, concluir, reabrir e excluir a tarefa.
