# Roadmap — Omnia Optimizer (Fila Consolidada para Próxima Versão Única)

> Regra do projeto: acumular, refinar e implementar a fila abaixo em **uma única versão fechada** (evitando subir versões picotadas).

---

## Item 1 — Resolução de Bugs & Estabilidade
- Revisar e corrigir eventuais falhas visuais/funcionais encontradas nos testes reais da `v7.0` no S23 Ultra (ciclo completo pós-enxugamento).
- Padronizar captura de exceções não tratadas (`CrashHandler`) + log estruturado de ações Shizuku para diagnóstico rápido.

---

## Item 2 — "Analisar com IA" (Diagnóstico Assistido por Prompt Pronto)
- Nova seção/tela dedicada que gera automaticamente um **pacote compacto de diagnóstico** (`omnia-diagnostico.txt` ou resumo estruturado com: modelo/ROM, ciclo atual vs média limpa, top drains de tela ligada/apagada, wakelocks, apps fora do sono, RAM MemHogs e estado dos ajustes).
- **Prompt mestre pré-salvo** (otimizado para análise forense estilo S23 Ultra): instrui a IA a devolver exatamente *o que está bom*, *o que está ruim*, *quem está drenando*, e *quais ajustes fazer*.
- **Fluxo de 1 toque:**
  1. Copiar prompt + anexar/compartilhar o arquivo de leitura (`Intent.ACTION_SEND` direto para o app escolhido).
  2. Atalhos diretos para **Gemini**, **ChatGPT** e **Claude** (detectando se o app está instalado ou abrindo a versão web como fallback).

---

## Item 3 — Central de Configurações do App & Experiência (Inspiração aShell You)
Botão discreto de **engrenagem (`⚙️`) no canto superior direito** levando a uma tela limpa, exclusiva para configurar o próprio Omnia Optimizer:

1. **Look & Feel:**
   - Tema: **Claro**, **Escuro** ou **Automático (seguir sistema)**.
   - **Cores dinâmicas (Material You)** on/off.
   - **Feedback háptico (vibração sutil)** on/off.
   - **Idioma do app:** Português (BR) e Inglês inicialmente (estrutura pronta para Espanhol, Alemão, Russo/Coreano/Polonês).
2. **Comportamento:**
   - Controle de coleta automática ao carregar, alertas de bateria crítica e opções de confirmação antes de ações destrutivas.
3. **Atualização Automática:**
   - Switch **Verificar atualizações automaticamente** (on/off), canal **Estável (GitHub)** e opção de download direto do APK ou abrir página de releases.
4. **Logs & Histórico de Falhas:**
   - Visualizador interno de erros do app e falhas de comandos Shizuku.
   - Botão **Exportar configuração & logs** (`.zip` ou `.json/.txt` sem dados sensíveis).
5. **Reportar Problema (Estruturado para Dev):**
   - Usuário escreve 1 descrição curta do que aconteceu.
   - App monta automaticamente um pacote padronizado (`bug-report-omnia.zip`) contendo:
     - Descrição do usuário + tela/aba em que estava
     - Modelo, Android/SDK, versão da One UI, versão do Omnia (`versionName/Code`)
     - Estado do Shizuku e permissões (`DUMP`, `BATTERY_STATS`, `USAGE_STATS`)
     - Últimos erros/stacktraces (`crash.log`) e últimas 30 linhas de log de ações internas (sem dados pessoais)
   - Envio via **GitHub Issues** (template pré-preenchido) ou **E-mail / Telegram** com o `.zip` anexado.
6. **Sobre & Apoio (Doação Pix):**
   - Versão do app, licença/créditos, changelog resumido e botão **Apoiar o projeto** com **cópia rápida da chave Pix** (+ QR Code opcional).
7. **Blocos de Configurações Rápidas (Quick Settings Tiles do Android):**
   - Tiles nativos (`TileService`) opcionais para o usuário puxar na barra de notificações:
     - **Perfil Leve (ON/OFF)**
     - **Proteção de Carga 80% (ON/OFF)**
     - **Wi-Fi Econômico (ON/OFF)**
     - **Verificar Dreno Agora** (abre direto o Monitor de Dreno / coleta rápida)
     - **Taxa de Tela (60 Hz / 120 Hz)**

---

## Item 4 — Ícone Próprio na Barra de Notificações (Identidade Omnia)
- Substituir o ícone padrão de exclamação (`ic_dialog_alert` / alerta genérico do Android) nas notificações do app por um **ícone vetorial monocromático exclusivo do Omnia Optimizer** (`ic_omnia_notif.xml` — ex.: monograma **O** estilizado com raio/pulso minimalista, branco puro com fundo transparente no padrão Material/One UI).
- Reaproveitar a mesma identidade visual minimalista nos **Quick Settings Tiles** do Android.

---

## Item 5 — Integração Omnia ↔ Port Tweak (Arquitetura "Cérebro + Motor")
- **Separação limpa de responsabilidades (zero conflito pós-reboot):**
  - **Port Tweak (Motor de baixo nível):** mantém exclusivamente o que exige boot/sistema/overlay/kernel e que não persiste sem privilégio de sistema (props de boot, `floating_feature`/overlays, parâmetros de kernel/VM/WALT, desbloqueios profundos da ROM). Remove duplicidades que competem com os ajustes do Omnia.
  - **Omnia Optimizer (Cérebro & Painel):** controla tudo que é dinâmico, visual e reversível na hora (ciclos, Monitor de Dreno, Analisar com IA, Enxugamento One UI 6, Wi-Fi Econômico, Hz/AOD/Animações, Quick Settings Tiles, logs e backup).
- **Detecção mútua e ecossistema:**
  - O Port Tweak expõe uma assinatura simples (ex.: prop `omnia.tweak.version` / arquivo de status).
  - O Omnia detecta automaticamente se o Tweak está instalado/ativo, exibindo o selo **"Ecossistema Ativo (Omnia + Tweak)"** e o resumo das otimizações de baixo nível; caso não esteja, mostra de forma discreta o que o usuário desbloqueia instalando o Tweak.

---

## Fila Próxima Versão (Pós-v7.0)

### Item 6 — Correção do Compartilhamento (`BackupFileProvider`)
- **Causa raiz identificada:** [BackupFileProvider.java](file:///c:/Users/Guilherme/Documents/Codex/2026-10-27/referenced-chatgpt-conversation-this-is-an/work/omnia-universal-recovered/src/com/omnia/optimizer/BackupFileProvider.java) só resolvia arquivos em `OmniaOptimizer/Backup/`, enquanto `Reportar Problema` (`bugreports/*.zip`) e `Analisar com IA` (`ai_diag/*.txt`) gravavam em `getCacheDir()`.
- **Correção:** suportar rotas `backup/`, `bugreport/` e `ai/` no `BackupFileProvider` (incluindo MIME `text/plain`), garantindo envio perfeito pelo WhatsApp, Telegram, E-mail, Gemini, ChatGPT e Claude.

### Item 7 — Repaginação Visual Completa (Conforto Visual / Anti-Fadiga)
- Aguardando estudo e referências visuais do Guilherme para redesenhar a interface do zero com menos densidade de texto, mais respiro visual, contraste confortável (menos cansaço aos olhos) e hierarquia limpa.

### Item 8 — Expandir Enxugamento One UI 6 com Base One UI 8.5 (`itxjobe` + Reddit + XDA)
- *(Já salvo no código em `OneUi6CleanerController.java`)* Incluir os novos pacotes seguros validados da One UI 8.5 (`hotwordenrollment.okgoogle/xgoogle`, `mapsagent`, `ipsgeofence`, `omcagent`, `easysetup`, `dynamiclock`, `parentalcare`, `dkey`, `carkey`, `easyMover`, `dreams`, `partnerbookmarks`, `apps.tag`, `location.history`, `accessibility.scribe`, `ar.core`) nos grupos humanos do `OneUi6CleanerController`, mantendo a lista de proteção estrita (`intellivoiceservice`, `honeyboard`, `lool`, `smartcapture`, `webview`).

### Item 9 — Botão "Aplicar ao Iniciar (Start on Boot)"
- Interruptor em **Configurações → Comportamento** (e atalho rápido em **Ajustes**) para reaplicar automaticamente **Vulkan (`skiavk`)** e os **presets salvos** (Perfil Leve, Wi-Fi Econômico, Hz, Animações) logo após reiniciar o aparelho, no estilo do Burkan.
- **Execução inteligente pós-boot (`BOOT_COMPLETED`):**
  - Se o **Shizuku** (ou **Port Tweak** em root) já estiver ativo ao iniciar, aplica tudo automaticamente em segundo plano sem intervenção e registra no log.
  - Se o aparelho estiver sem root e o Shizuku precisar ser reativado após o reboot, exibe uma notificação discreta (com o ícone Omnia) com botão de 1 toque **"Reaplicar agora"** assim que o Shizuku subir.

---

## Decisão de Arquitetura — ADB Wi-Fi vs Shizuku
- **Recomendação:** **não** embutir pareamento ADB Wi-Fi próprio por enquanto; manter **Shizuku** como motor principal (evita duplicar código complexo de mDNS/TLS/pareamento Android 11+ e reduz risco de bugs). Apenas melhorar o cartão de status do Shizuku com botão direto para abrir o app Shizuku ou guia rápido de 3 passos se não estiver ativo.
