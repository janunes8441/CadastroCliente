package br.com.cadastro.view;

import br.com.cadastro.model.Cliente;

import javax.swing.*;
import javax.swing.text.MaskFormatter;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CadastroClienteApp extends JFrame {

    private static final long serialVersionUID = 1L;

    private JTextField nomeField;
    private JFormattedTextField cpfField;
    private JFormattedTextField cepField;
    private JFormattedTextField numeroField;
    private JTextField logradouroField;
    private JTextField bairroField;
    private JTextField cidadeField;
    private JTextField estadoField;
    private JFormattedTextField telefoneField;

    private JButton inserirButton;
    private JButton editarButton;
    private JButton salvarButton;
    private JButton cancelarButton;
    private JButton excluirButton;

    private Cliente cliente;
    private Cliente clienteBackup;

    public CadastroClienteApp() {
        setTitle("Cadastro de Cliente");
        setSize(600, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int leftMargin = 37; // 1 cm
        int gap = 19;        // 0,5 cm

        // Campos
        nomeField = new JTextField();
        cpfField = new JFormattedTextField();
        cepField = new JFormattedTextField();
        numeroField = new JFormattedTextField();
        logradouroField = new JTextField();
        bairroField = new JTextField();
        cidadeField = new JTextField();
        estadoField = new JTextField();
        telefoneField = new JFormattedTextField();

        // Botões
        inserirButton = new JButton("Inserir");
        editarButton = new JButton("Editar");
        salvarButton = new JButton("Salvar");
        cancelarButton = new JButton("Cancelar");
        excluirButton = new JButton("Excluir");

        // Layout
        int y = 0;

        String[] labels = {"Nome:*", "CPF:*", "CEP:", "Número:", "Logradouro:", "Bairro:", "Cidade:", "Estado:", "Telefone:"};
        JComponent[] fields = {nomeField, cpfField, cepField, numeroField, logradouroField, bairroField, cidadeField, estadoField, telefoneField};

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = y; gbc.weightx = 0.0; gbc.insets = new Insets(5, leftMargin, 5, 37);
            add(new JLabel(labels[i]), gbc);

            gbc.gridx = 1; gbc.weightx = 1.0; gbc.insets = new Insets(5, gap, 5, 37);
            add(fields[i], gbc);
            y++;
        }

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.add(inserirButton);
        buttonPanel.add(editarButton);
        buttonPanel.add(salvarButton);
        buttonPanel.add(cancelarButton);
        buttonPanel.add(excluirButton);

        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 2; gbc.insets = new Insets(10, leftMargin, 5, 37);
        add(buttonPanel, gbc);

        aplicarMascaras();
        bloquearFormulario(true);

        // Ações dos botões
        inserirButton.addActionListener(e -> {
            clienteBackup = null;
            limparCampos();
            bloquearFormulario(false);
            nomeField.requestFocus();
        });

        editarButton.addActionListener(e -> {
            if (cliente == null) {
                JOptionPane.showMessageDialog(this, "Nenhum cliente selecionado para editar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            } else {
                clienteBackup = clonarCliente(cliente);
                bloquearFormulario(false);
                nomeField.requestFocus();
            }
        });

        salvarButton.addActionListener(e -> {
            List<JTextField> camposVazios = validarObrigatorios();
            if (camposVazios.isEmpty()) {
                salvarCliente();
                bloquearFormulario(true);
            } else {
                // Monta mensagem com todos os campos obrigatórios que faltam
                StringBuilder msg = new StringBuilder("Preencha os campos obrigatórios: ");
                for (int i = 0; i < camposVazios.size(); i++) {
                    JTextField campo = camposVazios.get(i);
                    if (campo == nomeField) msg.append("Nome");
                    else if (campo == cpfField) msg.append("CPF");
                    if (i < camposVazios.size() - 1) msg.append(", ");
                }
                JOptionPane.showMessageDialog(this, msg.toString(), "Aviso", JOptionPane.WARNING_MESSAGE);
                // Foco para o primeiro campo vazio
                camposVazios.get(0).requestFocus();
            }
        });

        cancelarButton.addActionListener(e -> {
            if (clienteBackup != null) {
                carregarCliente(clienteBackup);
            } else {
                limparCampos();
            }
            bloquearFormulario(true);
        });

        excluirButton.addActionListener(e -> {
            if (cliente != null) {
                int confirm = JOptionPane.showConfirmDialog(this, "Deseja realmente excluir este cliente?", "Confirmação", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    cliente = null;
                    limparCampos();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Nenhum cliente selecionado.", "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        });
    }

    private void aplicarMascaras() {
        try {
            MaskFormatter cpfMask = new MaskFormatter("###.###.###-##");
            cpfMask.setPlaceholderCharacter('_');
            cpfMask.install(cpfField);

            MaskFormatter cepMask = new MaskFormatter("#####-###");
            cepMask.setPlaceholderCharacter('_');
            cepMask.install(cepField);

            MaskFormatter numeroMask = new MaskFormatter("####");
            numeroMask.setPlaceholderCharacter('_');
            numeroMask.install(numeroField);

            MaskFormatter telefoneMask = new MaskFormatter("(##) #####-####");
            telefoneMask.setPlaceholderCharacter('_');
            telefoneMask.install(telefoneField);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void bloquearFormulario(boolean bloquear) {
        nomeField.setEnabled(!bloquear);
        cpfField.setEnabled(!bloquear);
        cepField.setEnabled(!bloquear);
        numeroField.setEnabled(!bloquear);
        logradouroField.setEnabled(!bloquear);
        bairroField.setEnabled(!bloquear);
        cidadeField.setEnabled(!bloquear);
        estadoField.setEnabled(!bloquear);
        telefoneField.setEnabled(!bloquear);

        salvarButton.setEnabled(!bloquear);
        cancelarButton.setEnabled(!bloquear);

        inserirButton.setEnabled(bloquear);
        editarButton.setEnabled(bloquear);
        excluirButton.setEnabled(bloquear);
    }

    private void limparCampos() {
        nomeField.setText("");
        cpfField.setText("");
        cepField.setText("");
        numeroField.setText("");
        logradouroField.setText("");
        bairroField.setText("");
        cidadeField.setText("");
        estadoField.setText("");
        telefoneField.setText("");
    }

    /**
     * Valida os campos obrigatórios.
     * @return lista de campos obrigatórios que estão vazios ou incompletos
     */
    private List<JTextField> validarObrigatorios() {
        List<JTextField> vazios = new ArrayList<>();
        if (nomeField.getText().trim().isEmpty()) vazios.add(nomeField);
        if (cpfField.getText().trim().isEmpty() || cpfField.getText().contains("_")) vazios.add(cpfField);
        return vazios;
    }

    private void salvarCliente() {
        if (cliente == null) {
            cliente = new Cliente();
        }

        cliente.setNome(nomeField.getText());
        cliente.setCpf(cpfField.getText());
        cliente.setCep(cepField.getText());
        cliente.setNumero(numeroField.getText());
        cliente.setLogradouro(logradouroField.getText());
        cliente.setBairro(bairroField.getText());
        cliente.setCidade(cidadeField.getText());
        cliente.setEstado(estadoField.getText());
        cliente.setTelefone(telefoneField.getText());

        JOptionPane.showMessageDialog(this, "Cliente salvo com sucesso!");
    }

    private void carregarCliente(Cliente c) {
        nomeField.setText(c.getNome());
        cpfField.setText(c.getCpf());
        cepField.setText(c.getCep());
        numeroField.setText(c.getNumero());
        logradouroField.setText(c.getLogradouro());
        bairroField.setText(c.getBairro());
        cidadeField.setText(c.getCidade());
        estadoField.setText(c.getEstado());
        telefoneField.setText(c.getTelefone());
    }

    private Cliente clonarCliente(Cliente c) {
        Cliente clone = new Cliente();
        clone.setNome(c.getNome());
        clone.setCpf(c.getCpf());
        clone.setCep(c.getCep());
        clone.setNumero(c.getNumero());
        clone.setLogradouro(c.getLogradouro());
        clone.setBairro(c.getBairro());
        clone.setCidade(c.getCidade());
        clone.setEstado(c.getEstado());
        clone.setTelefone(c.getTelefone());
        return clone;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CadastroClienteApp().setVisible(true));
    }
}
