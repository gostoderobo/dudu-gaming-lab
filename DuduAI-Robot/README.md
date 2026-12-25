# Dudu AI Robot v1.0

Projeto de plugin para o servidor Paper 26.4.1 build 90-beta.

## Recursos desta primeira versão
- Cria um robô visual usando ArmorStand equipado.
- Segue o dono por teleporte quando fica distante.
- Pode parar, vir até o dono e ser removido.
- Responde a algumas frases simples no chat iniciadas por `Dudu,`.

## Comandos
- `/dudu criar`
- `/dudu seguir`
- `/dudu parar`
- `/dudu vir`
- `/dudu remover`
- `/dudu ajuda`

## Limitações
Esta versão ainda não usa ChatGPT/API, não minera, não constrói e não luta. A integração com um modelo de IA requer uma API autorizada e configuração apropriada. O robô visual desta versão não é um NPC com navegação real: acompanha o jogador por teleporte quando fica a mais de cinco blocos.

## Compilação
O workflow `.github/workflows/duduai-build.yml` compila este projeto com Java 25 e publica o JAR como artefato do GitHub Actions.
