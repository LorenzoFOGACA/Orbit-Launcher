# ADR 0001: Base do projeto (etapa 1)

Status: aceito

## Decisões

1. **Multi-módulo desde o início.** `app`, `core:*` e `feature:*`. Módulos só são criados quando têm conteúdo real.
   Evita acoplamento entre telas e acelera builds incrementais. `core:common` é Kotlin puro (JVM) para testes rápidos.
2. **Hilt para injeção de dependência.** Integra bem com ViewModel e Compose. Adotado antes de haver Room/Firebase
   para que repositórios e fontes de dados entrem já injetáveis.
3. **Tempo injetável (`TimeSource`).** Relógio, prazos e recorrência dependem do horário. Injetar a fonte de tempo torna
   essa lógica testável sem depender do relógio real.
4. **Relógio atualiza uma vez por minuto**, alinhado à virada do minuto, e só enquanto a tela está visível
   (`WhileSubscribed`). Poupa bateria.
5. **Cores próprias, cor dinâmica desligada por padrão.** Mantém a identidade visual. O parâmetro `dynamicColor` existe
   e poderá virar opção em Ajustes.
6. **Tipografia: fonte do sistema por ora.** Não foi possível baixar e empacotar uma fonte nesta etapa. Uma fonte própria
   (arquivos em `res/font`, com licença compatível) será avaliada na etapa de acabamento.
7. **Sem permissões.** Nenhuma permissão declarada. Cada permissão futura exigirá um ADR com justificativa.
   Decisão já tomada: **não** usar `QUERY_ALL_PACKAGES`; a lista de apps usará `<queries>` e `LauncherApps`.
8. **`allowBackup=false`.** Dados de tarefas e família não devem ir para backups automáticos sem decisão explícita.
9. **Compatibilidade:** `minSdk 26` (Android 8.0), `targetSdk`/`compileSdk 35`. `java.time` está disponível nativamente
   a partir do minSdk, sem biblioteca de desugaring.
10. **Credenciais:** `google-services.json`, keystores e chaves ficam fora do repositório (`.gitignore`) e entram pela CI
    via secrets, a partir da etapa 5.
11. **Gradle Wrapper adiado.** Não pôde ser gerado no ambiente de desenvolvimento desta etapa. A CI usa o Gradle
    instalado pelo workflow. O wrapper será adicionado quando houver build local confirmado.
12. **Versões das dependências** são conservadoras e centralizadas em `gradle/libs.versions.toml`.
