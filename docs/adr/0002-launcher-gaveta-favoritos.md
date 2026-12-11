# ADR 0002: Launcher, gaveta de apps e favoritos (etapa 2)

Status: aceito

## Decisões

1. **Lista de apps via `LauncherApps` + `<queries>`.** O manifesto declara apenas a intent `MAIN/LAUNCHER` em `<queries>`.
   `QUERY_ALL_PACKAGES` **não** é usada (restrita pela Play Store e desnecessária aqui). A lista atualiza sozinha
   quando apps são instalados, removidos ou atualizados (`LauncherApps.Callback`).
2. **Apenas o perfil principal do usuário.** Apps de perfil de trabalho ficam para uma etapa futura.
3. **O próprio Orbit não aparece na gaveta.**
4. **Favoritos em DataStore (Preferences), não em Room.** Favoritos são preferência local de interface, específica do
   aparelho: dependem dos apps instalados nele e não devem ser sincronizados com a família. O Room fica reservado para os
   dados de domínio (tarefas, grupos), que precisam de consulta, relacionamento e sincronização (etapa 3).
   Os favoritos guardam `pacote/activity`, na ordem em que foram fixados. Favoritos de apps desinstalados somem da tela,
   mas a chave permanece: se o app voltar, o favorito reaparece.
5. **Busca** em memória, sem acento e sem diferenciar maiúsculas. Ordem: começa com o texto, uma palavra começa com ele,
   contém no nome, contém no pacote. A tecla de busca do teclado abre o primeiro resultado.
6. **Launcher padrão.** `intent-filter` `MAIN + HOME + DEFAULT` e `launchMode=singleTask`. Pedido via `RoleManager`
   (Android 10+). Se o sistema não mostrar o diálogo (recusas repetidas) ou antes do Android 10, abre os ajustes de app
   inicial. A detecção de "resposta instantânea" é uma heurística conhecida e pode variar entre fabricantes. O aviso
   na tela inicial some assim que o Orbit se torna o padrão (reavaliado em `onResume`).
7. **Sem biblioteca de navegação por enquanto.** A gaveta é uma camada sobre a tela inicial, controlada por
   `LauncherViewModel`. O botão Home com o Orbit aberto chega por `onNewIntent` e fecha a gaveta. "Voltar" na tela
   inicial é ignorado (comportamento esperado de launcher); na gaveta, fecha-a.
8. **Módulos novos:** `core:model` (tipos), `core:data` (repositórios e acesso ao sistema), `core:ui` (componentes de app).
   As features dependem de `core:data`, que reúne interfaces e implementações. Se isso atrapalhar os testes, a interface
   é separada em `core:domain`.
9. **Ícones:** carregados sob demanda, com cache em memória (200 itens). O cache não é invalidado quando um app é
   atualizado (limitação conhecida; o ícone novo aparece na próxima abertura do processo).
10. **Sem ação "Desinstalar".** Exigiria a permissão `REQUEST_DELETE_PACKAGES`. A ação "Informações do app" abre a tela
    do sistema, de onde a pessoa pode desinstalar.
11. **Plano de fundo sólido.** O fundo transparente com o papel de parede do sistema não foi adotado: manter a identidade
    visual e o contraste consistentes é prioridade. Pode virar opção em Ajustes.

## Limitações conhecidas

- Sem pastas, sem reordenação de favoritos, sem atalhos de app (shortcuts) nem widgets.
- Sem badges de notificação nos ícones (exigiria acesso às notificações).
- O gesto de deslizar para cima funciona em áreas livres; sobre a lista de favoritos prevalece a rolagem.
