# Play Console answers (R6-03, R6-04, R6-05)

> Ready to copy into the Play Console. Labels and texts in pt-BR, as the console shows them; the exact wording of a label may differ. Checked on 2026-12-22 against the app 0.9.1.4, the published privacy policy and the Play help page on Data safety. **Review again with the paid nickname change (R6-07)**: see the last section.

## 1. Conteúdo do app
| Item | Resposta |
|---|---|
| Política de privacidade | `https://kal9941.github.io/salve-o-boneco/privacidade/` |
| Anúncios | Não, o app não contém anúncios |
| ID de publicidade | Não usa (a permissão `AD_ID` não está no app) |
| Público-alvo | 13–15, 16–17 e 18+; não atrai crianças de propósito |
| App governamental, recursos financeiros, saúde, notícias | Não |

**Acesso ao app:** parte das funções exige login. O console pede uma conta de teste (o revisor não usa a própria) e instruções em inglês. Use uma conta Google criada só para isso, sem verificação em duas etapas; o e-mail e a senha são digitados pelo operador no console e **nunca** ficam neste arquivo.

> The game opens as a guest, no sign-in needed: tap "Jogar" to play. The word of the day and the ranking need an account: on the home screen tap "Entrar", then "Entrar com Google", and choose the Google test account provided here. The app has no password of its own.

A tela de consentimento do Google Cloud está em produção desde 2026-12-22.

## 2. Segurança dos dados
**Perguntas gerais**
| Pergunta | Resposta |
|---|---|
| O app coleta ou compartilha dados do usuário? | Sim |
| Todos os dados são criptografados em trânsito? | Sim |
| Como o usuário cria a conta? | Login por outro serviço (OAuth: Google) |
| URL para excluir a conta | `https://kal9941.github.io/salve-o-boneco/excluir-conta/` |
| Dá para apagar dados sem excluir a conta? | Não (com conta, só a exclusão completa; o convidado apaga tudo em "Apagar meus dados") |

**Tipos de dados.** Em todos: **Coletado = sim · Compartilhado = não · Processado de forma temporária (efêmera) = não.**

| Categoria › tipo | Obrigatório? | Finalidades | O que é no app |
|---|---|---|---|
| Informações pessoais › Nome | Opcional | Funcionalidade do app, Gerenciamento da conta | nome da conta Google e apelido |
| Informações pessoais › Endereço de e-mail | Opcional | Gerenciamento da conta | e-mail da conta Google |
| Informações pessoais › IDs de usuários | Obrigatório | Funcionalidade do app, Gerenciamento da conta, Prevenção a fraudes | identificador do jogador (convidado também) e da conta Google |
| Informações pessoais › Outras informações | Opcional | Gerenciamento da conta | endereço da foto de perfil que o Google envia (a foto não é copiada) |
| Atividade no app › Interações com o app | Obrigatório | Análise | telas abertas antes de uma falha, no relatório de erro |
| Atividade no app › Outras ações | Obrigatório | Funcionalidade do app, Prevenção a fraudes | partidas, letras, dicas, pontos, nível, sequência |
| Informações e desempenho do app › Registros de falhas | Obrigatório | Análise | relatórios do Crashlytics |
| Informações e desempenho do app › Diagnóstico | Obrigatório | Análise | tempo e resultado das chamadas ao servidor, modelo e versão do Android |
| IDs do dispositivo ou outros › IDs do dispositivo ou outros | Obrigatório | Análise | identificadores de instalação do Firebase |

**Não marcar:** localização, informações financeiras, saúde, mensagens, fotos e vídeos, áudio, arquivos, agenda, contatos, navegação na Web, apps instalados, histórico de pesquisa.

**Por que "não compartilhado":** Supabase e Google (Crashlytics) tratam os dados em nome do app, e o Play não conta prestador de serviço como compartilhamento. O apelido aparece no ranking porque o jogador o escolheu para isso.

**Pontos de julgamento** (não há regra expressa; a escolha é a mais cautelosa): o endereço da foto em "Outras informações"; as telas do relatório de erro em "Interações com o app". O endereço IP fica nos registros dos servidores e não é usado para descobrir a localização, por isso "Localização" não é marcada.

## 3. Classificação do conteúdo
Categoria: **Jogo**. E-mail de contato: o do jogo. Responda por tema:

| Tema | Resposta |
|---|---|
| Contém inferências, referências ou representações de violência? | **Sim** (forca) |
| Violência ou violência implícita contra seres humanos? | **Sim** (boneco de palitos de forma humana) |
| Personagens inocentes ou indefesas que podem sofrer lesões graves ou fatais? | **Não** (o boneco é apagado como lápis; nenhuma lesão ou morte aparece) |
| Sangue, ferimentos, terror | Não |
| Sexo, nudez, linguagem imprópria, drogas, álcool, tabaco | Não |
| Apostas, simuladas ou reais | Não |
| Usuários interagem ou trocam conteúdo | Sim: apelidos aparecem no ranking público. Não há chat, imagens nem mensagens |
| Compartilha a localização do usuário | Não |
| Compras digitais | Não (muda com a R6-07) |

Perguntas que se abrem depois do "sim":

| Pergunta | Resposta |
|---|---|
| Ambiente da violência | Fantástico |
| Estilo pixelizado ou infantil? | Não (desenho a lápis simples, não dirigido a crianças pequenas) |
| Reações à violência | Irrealista |
| Forma como é apresentada | Implícito, mas não visualizado |
| Nível de sangue | Nenhum |
| Cenário de guerra realista ou histórico? | Não |
| Sons violentos, personagens sinistras ou tom macabro? | Não |

**Por que "sim" para violência:** a pergunta inclui inferências e referências, e o desenho tem uma forca com um boneco pendurado. A cada erro uma parte dele é apagada; na derrota o texto é "O boneco sumiu". Não há sangue, dor nem morte encenada. A terceira resposta é a única de julgamento; a alternativa mais cautelosa é "Sim, com penalizações", porque a derrota encerra a partida.

Se perguntarem sobre moderação: os apelidos passam por um filtro de termos proibidos. A partir da versão 0.10.0.1 o app **tem** denúncia de apelido e opção de ocultar jogador no ranking: responda "sim" se a pergunta aparecer para essa versão ou posterior (até a 0.9.2.1, "não"). Um apelido denunciado por 3 pessoas some para todos até a análise.

## 4. Página da loja (pt-BR)
**Nome (30):** Salve o Boneco

**Descrição breve (80):**
> Adivinhe a palavra antes que o boneco suma. Palavra do dia, ranking e treino.

**Descrição completa (4000):**
> Uma palavra escondida, cinco erros e um boneco que vai sumindo. Você consegue salvá-lo?
>
> Salve o Boneco é o jogo clássico de adivinhar palavras, em português e com cara de caderno. Abra e jogue: não precisa criar conta.
>
> COMO FUNCIONA
> • Escolha as letras e descubra a palavra antes do quinto erro.
> • Ficou difícil? Use uma dica em troca de alguns pontos.
> • Ganhe pontos e suba de nível.
>
> PALAVRA DO DIA
> • Uma palavra por dia, a mesma para todo mundo, valendo pontos em dobro.
> • Acerte vários dias seguidos e ganhe bônus pela sequência.
>
> RANKING
> • Veja sua posição no dia, na semana e no mês.
> • Só o seu apelido aparece para os outros jogadores.
>
> SEM INTERNET
> • Continue no modo treino, com dicas grátis e sem valer pontos.
>
> E MAIS
> • Sem anúncios.
> • Modo escuro.
> • Lembrete diário opcional.
> • Entre com o Google para guardar seu progresso.
>
> A palavra do dia e o ranking precisam de uma conta Google. As partidas que valem pontos precisam de internet.

**Imagens:** `docs/store/` (ícone, destaque e 4 capturas). **Categoria:** Jogos › Palavras. **País:** Brasil.

## 5. Convite para o teste fechado
Pelo menos 12 pessoas participando por 14 dias seguidos. Peça antes o e-mail da conta Google que cada uma usa na Play Store, e troque o texto entre colchetes pelo link.

> Oi! Fiz um jogo de adivinhar palavras para Android, o Salve o Boneco, e preciso de ajuda para publicá-lo na Play Store. O Google exige 12 pessoas testando por 14 dias seguidos.
>
> É rápido:
> 1. Abra este link no celular e toque em participar: [LINK DO TESTE]
> 2. Instale o jogo pela Play Store.
> 3. Fique com ele instalado por 14 dias e jogue quando quiser. A palavra do dia leva um minuto.
>
> Se algo der errado, me mande um print. Obrigado!

## 6. Rever com a troca de apelido paga (R6-07)
- Segurança dos dados: acrescentar Informações financeiras › Histórico de compras.
- Classificação do conteúdo: compras digitais = sim, e enviar o questionário de novo.
- Política de privacidade: parágrafo sobre a compra.
