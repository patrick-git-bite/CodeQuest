# Artes do CodeQuest

Imagens fornecidas por Patrick em 02/10/2026 para o projeto academico.

- Avatares: Aprendiz, Bardo, Paladino, Guerreiro, Warlock e Sorcerer, gerados com Manus conforme informado pelo autor do projeto.
- Cenas de acao: seis imagens correspondentes, fornecidas por Patrick. A ferramenta utilizada para gerar todas as cenas ainda deve ser confirmada.
- Avatares originais: PNG RGBA, 128 x 128 pixels.
- Cenas originais: PNG, 1920 x 1920 pixels. A maioria possui fundo de cenario opaco.

As imagens foram preservadas sem alteracao; Swing redimensiona apenas a exibicao. Nao ha licenca publica explicitamente atribuida a estes arquivos. Antes de redistribuir as artes fora do trabalho, conferir os termos das ferramentas utilizadas e registrar as permissoes aplicaveis.

## Efeitos Sonoros e Locucoes (`resources/sons/`)

- Arquivos WAV estereo (16-bit PCM, 44.1 kHz) preparados para o projeto academico CodeQuest em 26/11/2026:
  - `hit_erro.wav`: efeito sonoro classico de dano ("oof") para fins estritamente educacionais/demonstrativos em aula;
  - `masmorra_bloqueada.wav` e `masmorra_entrar.wav`: efeitos sintetizados de portao trancado e abertura de masmorra;
  - `*_acerto.wav` (6 arquivos): sons de ataque/acerto exclusivos por Ordem ao concluir desafios;
  - `*_previa.wav` (6 arquivos): previas instrumentais curtas de cada Ordem na tela de selecao;
  - `*_inicio.wav`, `*_ordem.wav` e `*_veterano.wav` (18 arquivos): locucoes epicas de RPG em portugues geradas localmente com o modelo neural open-source Kokoro-82M (`pm_santa`, licenca Apache 2.0 via `sherpa-onnx`) combinadas aos temas orquestrais de inicio (Nivel 1), despertar da Ordem (Nivel 3) e Ascensao Veterana (Nivel 5+).