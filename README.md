
## Inicialização

No terminal, na raiz do projeto: `docker compose up --build -d`

Depois: `docker compose ps`


## Postman

Importe o json:  `postman/Trabalho-POOW2.postman_collection.json`.

Para testar, execute nesta ordem:

1. Faça login como administrador, cadastre o gerente e faça login como gerente.
2. Cadastre o restaurante e a mesa; cadastre o cliente e faça login como cliente.
3. Consulte a disponibilidade, cadastre a reserva, confirme com o gerente e cancele com o cliente.
4. Consulte novamente a disponibilidade. As demais requisições podem ser testadas separadamente, respeitando as condições descritas em cada uma.
