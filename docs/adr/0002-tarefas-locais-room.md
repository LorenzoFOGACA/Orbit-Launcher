# ADR 0002 — Persistência local de tarefas com Room

## Status
Aceita para a Etapa 3.

## Contexto
O Orbit precisa armazenar tarefas localmente antes de introduzir contas e sincronização familiar. A funcionalidade deve permanecer utilizável sem internet.

## Decisão
Usar Room no módulo `core:data`, com `TaskEntity`, `TaskDao`, `OrbitDatabase` e `TaskRepository`. A interface da home consome o repositório por meio de `HomeViewModel` e StateFlow. A data de vencimento é persistida como epoch milliseconds; a UI converte para o fuso local.

## Consequências
- As tarefas persistem entre reinicializações do processo.
- Não é necessária conexão de rede.
- A sincronização multiaparelho e a resolução de conflitos ficam para etapas posteriores.
- Alterações futuras no esquema exigirão migrações Room.
