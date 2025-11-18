

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;

public class ConsultaPokemon {
    public static void main(String[] args) throws IOException, InterruptedException {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Digite o nome ou ID do Pokémon (ex: pikachu, ditto, 25): ");
        String pokemonNome = scanner.nextLine().toLowerCase();
        scanner.close();

        String url = "https://pokeapi.co/api/v2/pokemon/" + pokemonNome + "/";

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        System.out.println("\nBuscando dados do " + pokemonNome + "...");

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200){
            System.out.println("--- ENCONTRADO! (Status 200 OK) ---");

            String jsonResposta = response.body();

            String nomeRealCru = extrairValor(jsonResposta, "name");
            String id = extrairValor(jsonResposta, "id");
            String altura = extrairValor(jsonResposta, "height");
            String peso = extrairValor(jsonResposta, "weight");
            String urlImagem = extrairValor(jsonResposta, "front_default");

            String nomeFormato = capitalizar(nomeRealCru);

            System.out.println("\n===== Finha do Pokémon =====");
            System.out.println("Nome: " + nomeFormato);
            System.out.println("ID (N° da Pokédex): " + id);
            System.out.println("Altura: " + altura + " (decimetros)");
            System.out.println("Peso: " + peso + " (hectogramas)");
            System.out.println("===============================");

            System.out.println("URL da Imagem: " +urlImagem);
            System.out.println("\n(Copie e cole a URL da Imagem no seu navegador para ver!)");
        } else if (response.statusCode() == 404) {
            System.out.println("--- ERRO 404: Pokémon não encontrado! ---");
            System.out.println("Verifique se o nome está correto.");
        }else {
            System.out.println("Falha ao consultar. Código " + response.statusCode());
        }
    }

    private static String extrairValor(String json, String chave){
        try{
            String chaveDeBuscaAspas = "\"" + chave + "\":\"";
            String chaveDeBUscaNumeros = "\"" + chave + "\":\"";

            int indiceInicioChave = json.indexOf(chaveDeBuscaAspas);
            boolean valorTemAspas = true;
            if (indiceInicioChave == -1){
                indiceInicioChave = json.indexOf(chaveDeBUscaNumeros);
                valorTemAspas = false;
                if (indiceInicioChave == -1) return  "n/a (chave '" +chave + "' não encontrada)" ;
            }

            int indiceInicioValor = indiceInicioChave + (valorTemAspas ? chaveDeBuscaAspas.length() : chaveDeBUscaNumeros.length());
             int indiceFimValor;
             if (valorTemAspas){ indiceFimValor = json.indexOf("\"", indiceInicioValor);
             }else {
                 indiceFimValor = json.indexOf(",", indiceInicioValor);
             }

             return json.substring(indiceInicioValor, indiceFimValor);
        }catch (Exception e){
            return "n/a (erro no parse: " + e.getMessage() +")";
        }
    }

    private static String capitalizar(String str){
        if (str == null || str.isEmpty()){
            return str;
        }
        return Character.toUpperCase(str.charAt(0)) + str.substring(1);
    }
}