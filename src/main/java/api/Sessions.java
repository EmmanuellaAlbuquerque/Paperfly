package api;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sessões da API, em memória.
 *
 * Substitui o LoginForm do console: em vez de um menu que barra a entrada, o
 * cliente troca login e senha por um token opaco e o envia em
 * `Authorization: Bearer <token>`.
 *
 * As sessões morrem com o processo — não há aqui expiração nem persistência,
 * o que basta para uma instância só e é o limite honesto desta implementação.
 */
public class Sessions {
  private static final SecureRandom RANDOM = new SecureRandom();

  private final Map<String, String> loginByToken = new ConcurrentHashMap<String, String>();

  public String open(String login) {
    byte[] bytes = new byte[32];
    RANDOM.nextBytes(bytes);

    String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    loginByToken.put(token, login);
    return token;
  }

  public String loginOf(String token) {
    return token == null ? null : loginByToken.get(token);
  }

  public void close(String token) {
    if (token != null) {
      loginByToken.remove(token);
    }
  }
}
