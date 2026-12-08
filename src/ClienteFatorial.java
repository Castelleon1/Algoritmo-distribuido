import java.io.*;
import java.math.BigInteger;
import java.net.*;
import java.util.Scanner;

public class ClienteFatorial {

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

        System.out.println("=== MAQUINA 2 (NO TRABALHADOR) ===");
        System.out.print("Digite o IP do Servidor (ou aperte ENTER para 255.12.170.171): ");
        String ipServidor = teclado.nextLine().trim();

        // Se apertar apenas Enter, usa localhost para rodar na mesma máquina
        if (ipServidor.isEmpty()) {
            ipServidor = "172.12.175.16";
        }

        System.out.println("\nConectando em " + ipServidor + ":" + porta + "...");

        try (Socket socket = new Socket(ipServidor, porta)) {
            System.out.println("-> Conectado ao Servidor com sucesso!\n");

            DataInputStream entrada = new DataInputStream(socket.getInputStream());
            DataOutputStream saida = new DataOutputStream(socket.getOutputStream());

            // 1. Recebe o intervalo enviado pelo Servidor
            int inicio = entrada.readInt();
            int fim = entrada.readInt();
            System.out.println("-> Tarefa recebida: calcular de " + inicio + " ate " + fim);

            // 2. Faz o cálculo
            BigInteger fatParcial = calcularIntervalo(inicio, fim);
            System.out.println("-> Calculo concluido! Resultado parcial: " + fatParcial);

            // 3. Devolve o resultado pela rede
            System.out.println("-> Enviando resultado de volta ao Servidor...");
            saida.writeUTF(fatParcial.toString());
            saida.flush();

            System.out.println("\nTarefa finalizada com sucesso!");
        } catch (IOException e) {
            System.err.println("Nao foi possivel conectar ao servidor em " + ipServidor);
            System.err.println("Verifique se o Servidor ja foi iniciado e se o Firewall nao esta bloqueando.");
        } finally {
            teclado.close();
        }
    }
}