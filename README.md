# 📦 Sistema de Controle de Estoque em Java

![Java](https://img.shields.io/badge/Java-ED8B00?style=flat&logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=flat&logo=apache-maven&logoColor=white)
![Database](https://img.shields.io/badge/Database-H2-blue)

Um sistema robusto desenvolvido 100% em Java para o gerenciamento de produtos, controle de quantidades e fluxo de entradas e saídas de mercadorias.

## 📄 Sobre o Projeto

Este é um projeto focado em **Lógica de Negócios** e **Persistência de Dados**. O objetivo foi criar uma solução funcional que simula o ambiente real de uma loja ou empresa que precisa monitorar seu inventário para evitar rupturas ou excessos de estoque.

O projeto segue a estrutura padrão de desenvolvimento Java com **Maven**, organizando dependências e build de forma profissional.

## ✨ Funcionalidades

O sistema foi projetado para cobrir o ciclo de vida do produto no estoque:

- [x] **Cadastro de Produtos:** Registro de novos itens com detalhes (nome, descrição, preço).
- [x] **Persistência de Dados:** Todas as informações são salvas em banco de dados local (`codeline_db`), garantindo que nada se perca ao fechar o programa.
- [x] **Controle de Quantidade:** Monitoramento exato de quantos itens existem.
- [x] **Entradas e Saídas:** Registro de movimentações para manter o saldo sempre atualizado.
- [x] **Consultas:** Facilidade para buscar produtos cadastrados.

## 🛠️ Tecnologias Utilizadas

- **Linguagem:** Java (JDK 8+)
- **Gerenciador de Dependências:** Apache Maven (`pom.xml`)
- **Banco de Dados:** H2 Database (Arquivo local `codeline_db.mv.db`)
- **Arquitetura:** MVC (Model-View-Controller) / DAO Pattern *[Ajuste conforme sua estrutura real]*

## 🚀 Como Rodar o Projeto

### Pré-requisitos
Você precisa ter o [Java JDK](https://www.oracle.com/java/technologies/downloads/) e o [Maven](https://maven.apache.org/) instalados na sua máquina.

1. **Clone o repositório:**
   ```bash
   git clone [https://github.com/seu-usuario/seu-repositorio.git](https://github.com/seu-usuario/seu-repositorio.git)
