# Orbit Launcher — Etapa 3

## Entregue no código-fonte

- Persistência local de tarefas com Room (`orbit.db`).
- Repositório de tarefas e DAO.
- Criação e edição de tarefas.
- Exclusão com confirmação.
- Conclusão e reabertura por checkbox.
- Título obrigatório e descrição opcional.
- Prioridades baixa, normal, alta e urgente.
- Data e horário opcionais com seletores nativos Android.
- Exibição das tarefas na tela inicial, antes dos favoritos.
- Ordenação por estado, vencimento, prioridade e criação.
- Testes unitários das regras de título e ordenação.

## Limites desta etapa

- Não há login, contas ou grupos familiares.
- Não há sincronização entre aparelhos.
- Não há notificações nesta etapa.
- Não há teste instrumentado do Room em dispositivo/emulador incluído.

## Validação pendente

O ambiente usado para preparar esta entrega não possui Gradle instalado nem Android SDK configurado. Portanto, não foi possível executar `testDebugUnitTest` ou `assembleDebug` aqui. O workflow do GitHub Actions existente executará os testes e a compilação quando o ZIP for enviado ao repositório.
