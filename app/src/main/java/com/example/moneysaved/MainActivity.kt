package com.example.moneysaved

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items // IMPORTANTE: adicione este import manualmente
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    // Inicialização do Banco de Dados
    private val db by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "finance_db"
        ).build()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dao = db.transacaoDao()

        setContent {
            MaterialTheme {
                // Estados da tela: decidem o que mostrar
                val listaTransacoes by dao.listarTudo().collectAsState(initial = emptyList())
                var exibirFormulario by remember { mutableStateOf(false) }

                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {

                    // Scaffold organiza a estrutura básica (barra superior, botão flutuante)
                    Scaffold(
                        floatingActionButton = {
                            FloatingActionButton(onClick = { exibirFormulario = !exibirFormulario }) {
                                // Troca o ícone/texto baseada no estado
                                Text(if (exibirFormulario) "Ver Lista" else "+")
                            }
                        }
                    ) { padding ->
                        Box(modifier = Modifier.padding(padding)) {
                            if (exibirFormulario) {
                                // TELA A: Formulário
                                FormularioTransacao(onSalvar = { desc, valor, cat, tipo ->
                                    val novaTransacao = Transacao(
                                        descricao = desc,
                                        valor = valor,
                                        categoria = cat,
                                        tipo = tipo,
                                        data = System.currentTimeMillis()
                                    )
                                    // Salva no banco usando Coroutine
                                    lifecycleScope.launch {
                                        dao.inserir(novaTransacao)
                                        Log.d("DATABASE", "Inserido com sucesso: $desc")
                                        exibirFormulario = false // Volta para a lista após salvar
                                    }
                                })
                            } else {
                                // TELA B: Extrato
                                TelaExtrato(lista = listaTransacoes, onDeletar = { transacao ->
                                    lifecycleScope.launch { dao.deletar(transacao) }
                                })
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- FUNÇÕES COMPOSABLE (Podem ficar em outros arquivos para organizar) ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioTransacao(onSalvar: (String, Double, String, String) -> Unit) {
    var descricao by remember { mutableStateOf("") }
    var valor by remember { mutableStateOf("") }
    var categoriaSelecionada by remember { mutableStateOf("Alimentação") }
    var tipoSelecionado by remember { mutableStateOf("Saída") } // Você pode adicionar um seletor para isso depois
    var expandidoCategoria by remember { mutableStateOf(false) }

    val categorias = listOf("Alimentação", "Lazer", "Transporte", "Saúde", "Salário", "Outros")

    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Nova Transação", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = descricao,
            onValueChange = { descricao = it },
            label = { Text("Descrição") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = valor,
            onValueChange = { valor = it },
            label = { Text("Valor (R$)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        ExposedDropdownMenuBox(
            expanded = expandidoCategoria,
            onExpandedChange = { expandidoCategoria = !expandidoCategoria }
        ) {
            OutlinedTextField(
                value = categoriaSelecionada,
                onValueChange = {},
                readOnly = true,
                label = { Text("Categoria") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandidoCategoria) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expandidoCategoria,
                onDismissRequest = { expandidoCategoria = false }
            ) {
                categorias.forEach { item ->
                    DropdownMenuItem(
                        text = { Text(item) },
                        onClick = {
                            categoriaSelecionada = item
                            expandidoCategoria = false
                        }
                    )
                }
            }
        }

        Button(
            onClick = {
                val valorNumerico = valor.replace(",", ".").toDoubleOrNull() ?: 0.0
                onSalvar(descricao, valorNumerico, categoriaSelecionada, tipoSelecionado)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Salvar no Extrato")
        }
    }
}

@Composable
fun TelaExtrato(lista: List<Transacao>, onDeletar: (Transacao) -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Extrato Mensal", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        if (lista.isEmpty()) {
            Text("Nenhuma transação encontrada.")
        } else {
            // LazyColumn é o "RecyclerView" do Compose, eficiente para listas
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(lista) { transacao ->
                    ItemTransacao(transacao, onDeletar)
                }
            }
        }
    }
}

@Composable
fun ItemTransacao(transacao: Transacao, onDeletar: (Transacao) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = transacao.descricao, style = MaterialTheme.typography.titleMedium)
                Text(text = transacao.categoria, style = MaterialTheme.typography.bodySmall)
            }
            Text(
                text = "R$ ${transacao.valor}",
                color = if (transacao.tipo == "Entrada") Color(0xFF4CAF50) else Color.Red
            )
        }
    }
}