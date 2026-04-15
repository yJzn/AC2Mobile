package com.example.tarefa;

import android.app.AlertDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    EditText edtTitulo, edtDisciplina, edtDataEntrega, edtDescricao;
    Spinner spnPrioridade, spnFiltroPrioridade;
    CheckBox chkConcluida;
    Button btnSalvar, btnLimpar;
    ListView listViewTarefas;

    BancoHelper bancoHelper;

    ArrayList<Tarefa> listaTarefas;
    ArrayList<String> listaExibicao;
    ArrayAdapter<String> adapter;

    int tarefaSelecionadaId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        edtTitulo = findViewById(R.id.edtTitulo);
        edtDisciplina = findViewById(R.id.edtDisciplina);
        edtDataEntrega = findViewById(R.id.edtDataEntrega);
        edtDescricao = findViewById(R.id.edtDescricao);

        spnPrioridade = findViewById(R.id.spnPrioridade);
        spnFiltroPrioridade = findViewById(R.id.spnFiltroPrioridade);

        chkConcluida = findViewById(R.id.chkConcluida);

        btnSalvar = findViewById(R.id.btnSalvar);
        btnLimpar = findViewById(R.id.btnLimpar);

        listViewTarefas = findViewById(R.id.listViewTarefas);

        bancoHelper = new BancoHelper(this);

        configurarSpinners();
        carregarTarefas();

        btnSalvar.setOnClickListener(v -> salvarOuAtualizar());

        btnLimpar.setOnClickListener(v -> limparCampos());

        spnFiltroPrioridade.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                carregarTarefas();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        listViewTarefas.setOnItemClickListener((parent, view, position, id) -> {
            Tarefa tarefa = listaTarefas.get(position);

            tarefaSelecionadaId = tarefa.getId();
            edtTitulo.setText(tarefa.getTitulo());
            edtDisciplina.setText(tarefa.getDisciplina());
            edtDataEntrega.setText(tarefa.getDataEntrega());
            edtDescricao.setText(tarefa.getDescricao());

            selecionarSpinnerPorTexto(spnPrioridade, tarefa.getPrioridade());

            chkConcluida.setChecked(tarefa.getConcluida() == 1);

            btnSalvar.setText("Atualizar");
            Toast.makeText(MainActivity.this, "Tarefa carregada para edição", Toast.LENGTH_SHORT).show();
        });

        listViewTarefas.setOnItemLongClickListener((parent, view, position, id) -> {
            Tarefa tarefa = listaTarefas.get(position);

            new AlertDialog.Builder(MainActivity.this)
                    .setTitle("Excluir tarefa")
                    .setMessage("Deseja excluir a tarefa \"" + tarefa.getTitulo() + "\"?")
                    .setPositiveButton("Sim", (dialog, which) -> {
                        int resultado = bancoHelper.excluirTarefa(tarefa.getId());

                        if (resultado > 0) {
                            Toast.makeText(MainActivity.this, "Tarefa excluída com sucesso", Toast.LENGTH_SHORT).show();

                            if (tarefaSelecionadaId == tarefa.getId()) {
                                limparCampos();
                            }

                            carregarTarefas();
                        } else {
                            Toast.makeText(MainActivity.this, "Erro ao excluir tarefa", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Não", null)
                    .show();

            return true;
        });
    }

    private void configurarSpinners() {
        ArrayAdapter<CharSequence> adapterPrioridade = ArrayAdapter.createFromResource(
                this,
                R.array.prioridades,
                android.R.layout.simple_spinner_item
        );
        adapterPrioridade.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnPrioridade.setAdapter(adapterPrioridade);

        ArrayAdapter<CharSequence> adapterFiltro = ArrayAdapter.createFromResource(
                this,
                R.array.filtro_prioridades,
                android.R.layout.simple_spinner_item
        );
        adapterFiltro.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnFiltroPrioridade.setAdapter(adapterFiltro);
    }

    private void salvarOuAtualizar() {
        String titulo = edtTitulo.getText().toString().trim();
        String disciplina = edtDisciplina.getText().toString().trim();
        String dataEntrega = edtDataEntrega.getText().toString().trim();
        String prioridade = spnPrioridade.getSelectedItem().toString();
        String descricao = edtDescricao.getText().toString().trim();
        int concluida = chkConcluida.isChecked() ? 1 : 0;

        if (titulo.isEmpty()) {
            edtTitulo.setError("Informe o título");
            edtTitulo.requestFocus();
            return;
        }

        if (disciplina.isEmpty()) {
            edtDisciplina.setError("Informe a disciplina");
            edtDisciplina.requestFocus();
            return;
        }

        if (dataEntrega.isEmpty()) {
            edtDataEntrega.setError("Informe a data de entrega");
            edtDataEntrega.requestFocus();
            return;
        }

        if (tarefaSelecionadaId == -1) {
            long resultado = bancoHelper.inserirTarefa(
                    titulo, disciplina, dataEntrega, prioridade, descricao, concluida
            );

            if (resultado != -1) {
                Toast.makeText(this, "Tarefa salva com sucesso", Toast.LENGTH_SHORT).show();
                limparCampos();
                carregarTarefas();
            } else {
                Toast.makeText(this, "Erro ao salvar tarefa", Toast.LENGTH_SHORT).show();
            }
        } else {
            int resultado = bancoHelper.atualizarTarefa(
                    tarefaSelecionadaId, titulo, disciplina, dataEntrega, prioridade, descricao, concluida
            );

            if (resultado > 0) {
                Toast.makeText(this, "Tarefa atualizada com sucesso", Toast.LENGTH_SHORT).show();
                limparCampos();
                carregarTarefas();
            } else {
                Toast.makeText(this, "Erro ao atualizar tarefa", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void carregarTarefas() {
        Cursor cursor;
        String filtro = spnFiltroPrioridade.getSelectedItem() != null
                ? spnFiltroPrioridade.getSelectedItem().toString()
                : "Todas";

        if (filtro.equals("Todas")) {
            cursor = bancoHelper.listarTarefas();
        } else {
            cursor = bancoHelper.listarTarefasPorPrioridade(filtro);
        }

        listaTarefas = new ArrayList<>();
        listaExibicao = new ArrayList<>();

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Tarefa tarefa = new Tarefa(
                        cursor.getInt(cursor.getColumnIndexOrThrow(BancoHelper.COLUMN_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(BancoHelper.COLUMN_TITULO)),
                        cursor.getString(cursor.getColumnIndexOrThrow(BancoHelper.COLUMN_DISCIPLINA)),
                        cursor.getString(cursor.getColumnIndexOrThrow(BancoHelper.COLUMN_DATA)),
                        cursor.getString(cursor.getColumnIndexOrThrow(BancoHelper.COLUMN_PRIORIDADE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(BancoHelper.COLUMN_DESCRICAO)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(BancoHelper.COLUMN_CONCLUIDA))
                );

                listaTarefas.add(tarefa);

                String status = tarefa.getConcluida() == 1 ? "Concluída" : "Pendente";

                String texto = "Título: " + tarefa.getTitulo()
                        + "\nDisciplina: " + tarefa.getDisciplina()
                        + "\nData: " + tarefa.getDataEntrega()
                        + "\nPrioridade: " + tarefa.getPrioridade()
                        + "\nStatus: " + status;

                listaExibicao.add(texto);

            } while (cursor.moveToNext());
        }

        if (cursor != null) {
            cursor.close();
        }

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listaExibicao);
        listViewTarefas.setAdapter(adapter);
    }

    private void limparCampos() {
        edtTitulo.setText("");
        edtDisciplina.setText("");
        edtDataEntrega.setText("");
        edtDescricao.setText("");
        spnPrioridade.setSelection(0);
        chkConcluida.setChecked(false);
        tarefaSelecionadaId = -1;
        btnSalvar.setText("Salvar");
        edtTitulo.requestFocus();
    }

    private void selecionarSpinnerPorTexto(Spinner spinner, String texto) {
        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equalsIgnoreCase(texto)) {
                spinner.setSelection(i);
                break;
            }
        }
    }
}