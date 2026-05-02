package com.example.myapplication;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    int quantidade = 0;
    int precoBaseHamburguer = 20;
    int precoAdicional = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setTitle("HamburgueriaZ");
    }

    public void incrementar(View view) {
        if (quantidade == 10) {
            Toast.makeText(this, "Você não pode pedir mais de 10 hambúrgueres", Toast.LENGTH_SHORT).show();
            return;
        }
        quantidade++;
        exibirQuantidade(quantidade);
        atualizarResumo();
    }

    public void decrementar(View view) {
        if (quantidade == 0) {
            Toast.makeText(this, "O pedido mínimo é de 0 hambúrgueres", Toast.LENGTH_SHORT).show();
            return;
        }
        quantidade--;
        exibirQuantidade(quantidade);
        atualizarResumo();
    }

    private void exibirQuantidade(int numero) {
        TextView txtQuantidade = findViewById(R.id.txt_quantidade);
        txtQuantidade.setText("" + numero);
    }

    private void atualizarResumo() {
        CheckBox chkBacon = findViewById(R.id.chk_bacon);
        CheckBox chkQueijo = findViewById(R.id.chk_queijo);
        CheckBox chkOnion = findViewById(R.id.chk_onion);

        boolean temBacon = chkBacon.isChecked();
        boolean temQueijo = chkQueijo.isChecked();
        boolean temOnion = chkOnion.isChecked();

        int precoFinal = calcularPreco(temBacon, temQueijo, temOnion);
        TextView txtResumo = findViewById(R.id.txt_resumo);
        txtResumo.setText("R$ " + precoFinal);
    }

    // Chamado quando os checkboxes são clicados para atualizar o preço em tempo real
    public void onCheckboxClicked(View view) {
        atualizarResumo();
    }

    public void enviarPedido(View view) {
        EditText editNome = findViewById(R.id.edit_nome);
        String nome = editNome.getText().toString();

        if (nome.isEmpty()) {
            Toast.makeText(this, "Por favor, digite o seu nome", Toast.LENGTH_SHORT).show();
            return;
        }

        if (quantidade == 0) {
            Toast.makeText(this, "A quantidade deve ser maior que 0", Toast.LENGTH_SHORT).show();
            return;
        }

        CheckBox chkBacon = findViewById(R.id.chk_bacon);
        CheckBox chkQueijo = findViewById(R.id.chk_queijo);
        CheckBox chkOnion = findViewById(R.id.chk_onion);

        boolean temBacon = chkBacon.isChecked();
        boolean temQueijo = chkQueijo.isChecked();
        boolean temOnion = chkOnion.isChecked();

        int precoFinal = calcularPreco(temBacon, temQueijo, temOnion);
        String mensagemResumo = criarResumoPedido(nome, precoFinal, temBacon, temQueijo, temOnion);

        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:"));
        // Especifica o Gmail se possível
        intent.setPackage("com.google.android.gm");
        intent.putExtra(Intent.EXTRA_SUBJECT, "Pedido de HamburgueriaZ - " + nome);
        intent.putExtra(Intent.EXTRA_TEXT, mensagemResumo);

        try {
            startActivity(intent);
        } catch (android.content.ActivityNotFoundException ex) {
            // Se o Gmail não estiver instalado, tenta o seletor padrão
            intent.setPackage(null);
            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
            } else {
                Toast.makeText(this, "Nenhum aplicativo de e-mail encontrado", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private int calcularPreco(boolean addBacon, boolean addQueijo, boolean addOnion) {
        int precoBase = precoBaseHamburguer;
        if (addBacon) precoBase += precoAdicional;
        if (addQueijo) precoBase += precoAdicional;
        if (addOnion) precoBase += precoAdicional;
        return quantidade * precoBase;
    }

    private String criarResumoPedido(String nome, int preco, boolean addBacon, boolean addQueijo, boolean addOnion) {
        String resumo = "Nome: " + nome;
        resumo += "\nAdicional de Bacon? " + (addBacon ? "Sim" : "Não");
        resumo += "\nAdicional de Queijo? " + (addQueijo ? "Sim" : "Não");
        resumo += "\nAdicional de Onion Rings? " + (addOnion ? "Sim" : "Não");
        resumo += "\nQuantidade: " + quantidade;
        resumo += "\nTotal a pagar: R$ " + preco;
        resumo += "\nObrigado!";
        return resumo;
    }
}