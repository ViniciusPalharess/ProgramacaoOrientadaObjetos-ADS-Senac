# ProgramacaoOrientadaObjetos-ADS-Senac

### Herança

Robo é abstrata e guarda o que é comum a todos: dados, energia, pontos, resultados, validações e o cálculo do dano.
RoboOfensivo, RoboDefensivo e RoboEquilibrado estendem Robo e chamam super(...) no construtor, sem repetir atributos.
Cada subclasse tem dois construtores: um para cadastro novo (energia 100 e histórico zerado) e outro que recebe energia, vitórias, derrotas, empates e pontos, usado para reconstruir o robô a partir do banco.

### Polimorfismo

Uma única ArrayList<Robo> guarda os três tipos.
As subclasses sobrescrevem com @Override métodos da Robo:
getTipo(), nas três.
calcularAtaqueEfetivo(), no ofensivo (ataque + 5, sem alterar o atributo).
reduzirDanoRecebido(), no defensivo (−3, mínimo 2).
calcularDano chama esses métodos no agressor e no alvo, e quem decide o comportamento é o objeto. Não há instanceof nem if por tipo para calcular o dano.
Depois de ler o banco, o combate continua igual: o `Main` só chama `atacar`.

### Encapsulamento

Os atributos do robô são private, e as subclasses usam getters.
Não existe setter. Energia, pontos e resultados só mudam por métodos como atacar, registrarVitoria, registrarDerrota, registrarEmpate, registrarFolga e recuperarEnergia.
As validações ficam na Robo: nos construtores e em validarRecuperacao.
O SQL fica somente na RoboDAO. O `Main` não conhece comandos SQL e a Robo não conhece o banco.

---

## Persistência

### Estrutura

Robo, RoboOfensivo, RoboDefensivo e RoboEquilibrado concentram as regras de combate, validação e encapsulamento.
Conexao abre e fecha a conexão com o MySQL.
RoboDAO guarda todo o SQL: inserir, consultar, listar, atualizar e excluir.
PersistenciaException representa erro de acesso ao banco.
CodigoDuplicadoException representa código já cadastrado (erro 1062 do MySQL).
Main cuida do menu e do fluxo, e só mostra sucesso depois que o DAO confirma a gravação.

### Tabela `robo`

Uma única tabela para os três tipos, com a coluna `tipo` (Ofensivo, Defensivo ou Equilibrado).
O código é chave primária e as restrições (`NOT NULL` e `CHECK`) repetem as regras da Robo: código > 0, nome não vazio, ataque de 10 a 30, defesa de 0 a 20, energia de 0 a 100, contadores e pontos não negativos e tipo dentro dos três valores.
O script está em `sql/criar_tabela.sql`.

### Reconstrução das subclasses

Em `RoboDAO.reconstruir` o campo `tipo` decide qual subclasse criar (switch). Todos os atributos são lidos do banco (energia, vitórias, derrotas, empates e pontos) e passados ao construtor de reconstrução, então o robô volta com o estado que foi gravado, e não com os valores de um cadastro novo.
Tipo desconhecido ou registro que viole as regras da Robo gera `PersistenciaException`.

### Transações

- **Combate:** `atualizarCombate` desliga o autocommit, atualiza os dois robôs e faz `commit`. Se qualquer UPDATE falhar, faz `rollback` e nenhum dos dois fica gravado.
- **Rodada geral:** cada combate é uma transação independente. Se um falhar, a rodada é interrompida, os combates anteriores continuam gravados e o ponto de folga não é concedido.
- **Folga:** só é gravada depois que todos os combates da rodada terminam.
- **Falha de persistência:** os objetos alterados em memória são descartados e o estado real é recarregado do banco (`recarregarDoBanco`).

### Continuidade entre execuções

O banco é a única fonte dos dados. Não existem robôs de demonstração no código, então nada é duplicado ou sobrescrito ao abrir o programa. Ao fechar e abrir de novo, os participantes voltam com energia, pontos e histórico.

---

## Como configurar e executar

### 1. Criar o banco

Abra `sql/criar_tabela.sql` no MySQL Workbench e execute. O script cria o banco `atividadeRobo` e a tabela `robo`.
Atenção: o script contém `DROP TABLE IF EXISTS robo`, que apaga os dados existentes. Remova essa linha para preservar os dados.

### 2. Configurar a conexão

```properties
db.url=jdbc:mysql://localhost:3306/atividadeRobo
db.usuario=seu_usuario
db.senha=sua_senha
```

### 3. Compilar e executar

Na pasta `Atividade_Final`:

```bash
javac -cp ".:lib/mysql-connector-j-26.10.0.jar" *.java
java  -cp ".:lib/mysql-connector-j-26.10.0.jar" Main
```

Se o banco estiver inacessível, o programa avisa e encerra antes de mostrar o menu.

---

### Prints do banco

Tabela `robo` depois do cadastro dos cinco robôs e do combate entre Jackson e Sonia: Jackson ficou com 0 de energia e 1 derrota, e Sonia com 30 de energia, 1 vitória e 3 pontos. Os demais continuam com os valores iniciais.
![alt text](image-14.png)

Script de criação da tabela `robo` (`sql/criar_tabela.sql`), com chave primária e restrições:
![alt text](image-15.png)
![alt text](image-16.png)

## Demonstração

### Cadastro dos três tipos (opção 1)

Ofensivo (Sonia):
![alt text](image-7.png)

Defensivo (Claudia):
![alt text](image-8.png)

Equilibrado (Renan):
![alt text](image-9.png)

Equilibrado (Diogo):
![alt text](image-10.png)

### Listagem (opção 3)

![alt text](image-11.png)

### Combate (opção 4)

Jackson (ofensivo) contra Sonia (ofensivo):
![alt text](image-12.png)
![alt text](image-13.png)

Os dois têm 0 ponto, então começou o de menor código: Jackson. Em cada rodada o `Main` só chama `atacar`.

Jackson atacou Sonia na rodada 1 e causou 12 de dano.

- Ataque: 12 + 5 (bônus do ofensivo) = 17
- Defesa do alvo: 17 − 5 = 12 (já atende ao dano mínimo de 5)
- Rodada ímpar: sem bônus
- O ofensivo não reduz o dano recebido: **12**

Na rodada 2 (par), o mesmo ataque causou 12 + 5 = **17**.

Sonia atacou Jackson na rodada 1 e causou 19 de dano.

- Ataque: 30 + 5 (bônus do ofensivo) = 35
- Defesa do alvo: 35 − 16 = 19
- Rodada ímpar: sem bônus: **19**

Na rodada 2 (par), 19 + 5 = **24**.

Na rodada 5 Jackson chegou a 0 de energia e Sonia venceu com 30. O combate foi gravado com sucesso (transação com os dois robôs).

### Recuperação de energia (opção 5)

![alt text](image-5.png)

### Exclusão permitida (opção 9)

Só pode ser excluído o robô que nunca participou de um combate.
![alt text](image-6.png)

### Encerrar e reabrir o programa

![alt text](image-7.png)
![alt text](image-8.png)

Os mesmos participantes voltam com energia, pontos e resultados preservados.

### Código duplicado

![alt text](image-9.png)

O código é verificado antes (`existe`) e, mesmo que passe, a chave primária do banco barra a duplicidade e o DAO lança `CodigoDuplicadoException`.

### Falha controlada em um combate

![alt text](image-10.png)

Descreva aqui como a falha foi provocada. A transação desfez a atualização dos dois robôs e o banco ficou como estava antes do combate.

### Classificação (opção 7)

![alt text](image-11.png)

Critérios: pontos, vitórias, energia e, por último, menor código.

### Prints do banco

![alt text](image-12.png)
![alt text](image-13.png)
![alt text](image-14.png)

---

## Como a solução atende ao enunciado

**Encapsulamento:** os atributos da Robo são private e não há setters. O estado só muda por métodos da própria classe, que validam. A RoboDAO lê o estado pelos getters e grava, e o SQL não vaza para o `Main` nem para as regras de combate.

**Reconstrução das subclasses:** a coluna `tipo` define qual construtor de reconstrução é chamado, com todos os valores gravados. Esse switch é o único ponto que depende do tipo, e fica na leitura do banco.

**Consistência entre objetos e banco:** o combate é calculado em memória e só é confirmado depois do `commit` das duas atualizações. Se falhar, ocorre `rollback` e os objetos são recarregados do banco, então a memória nunca fica diferente do que foi gravado.
