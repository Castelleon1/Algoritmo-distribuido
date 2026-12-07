import java.io.*;
import java.math.BigInteger;
import java.net.*;
import java.util.Scanner;

public class ServidorFatorial {

    public static BigInteger calcularIntervalo(int inicio, int fim) {
        BigInteger resultado = BigInteger.ONE;
        for (int i = inicio; i <= fim; i++) {
            resultado = resultado.multiply(BigInteger.valueOf(i));
        }
        return resultado;
    }

    public static void main(String[] args) {
        int porta = 5000;
        Scanner teclado = new Scanner(System.in);

        System.out.println("=== MAQUINA 1 (SERVIDOR) ===");
        System.out.print("Digite o numero para calcular o fatorial (ex: 30): ");
        int numero = teclado.nextInt();
        int meio = numero / 2;

        try (ServerSocket servidor = new ServerSocket(porta)) {
            // Mostra o IP desta máquina para facilitar na hora de conectar a Máquina 2
            String ipLocal = InetAddress.getLocalHost().getHostAddress();
            System.out.println("\nServidor rodando! IP desta maquina: " + ipLocal + " | Porta: " + porta);
            System.out.println("Aguardando conexao da Maquina 2...\n");

            // 1. Aceita conexão do Cliente
            Socket cliente = servidor.accept();
            System.out.println("-> Maquina 2 conectada! (" + cliente.getInetAddress().getHostAddress() + ")");

            DataOutputStream saida = new DataOutputStream(cliente.getOutputStream());
            DataInputStream entrada = new DataInputStream(cliente.getInputStream());

            // 2. Envia a segunda metade do cálculo para a Máquina 2
            int inicioM2 = meio + 1;
            int fimM2 = numero;
            System.out.println("-> Enviando intervalo [" + inicioM2 + " a " + fimM2 + "] para a Maquina 2...");
            saida.writeInt(inicioM2);
            saida.writeInt(fimM2);
            saida.flush();

            // 3. Calcula a primeira metade localmente
            System.out.println("-> Calculando localmente intervalo [1 a " + meio + "]...");
            BigInteger fat1 = calcularIntervalo(1, meio);
            System.out.println("   Resultado local (Fat 1): " + fat1);

            // 4. Aguarda e recebe o resultado da Máquina 2
            System.out.println("-> Aguardando resultado da Maquina 2...");
            BigInteger fat2 = new BigInteger(entrada.readUTF());
            System.out.println("   Resultado recebido (Fat 2): " + fat2);

            // 5. Multiplica as duas partes e exibe o final
            BigInteger fatorialTotal = fat1.multiply(fat2);
            System.out.println("\n==========================================");
            System.out.println("FATORIAL DE " + numero + " = " + fatorialTotal);
            System.out.println("==========================================");

            cliente.close();
        } catch (IOException e) {
            System.err.println("Erro no servidor: " + e.getMessage());
        } finally {
            teclado.close();
        }
    }
}