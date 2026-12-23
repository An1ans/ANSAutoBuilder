package com.ans.aistudio.ai;
import java.net.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import com.sun.net.httpserver.*;
public class ProviderTest {
 public static void main(String[] args) throws Exception {
    for (String suffix : new String[]{"","/","/api","/api/","/api/chat/"})
      if (!"http://localhost/api/chat".equals(Model.ollamaEndpoint("http://localhost"+suffix))) throw new AssertionError();
    int count = 0;
    for (AiProvider provider: AiProvider.values()) {
      if(provider == AiProvider.HYBRID_AUTO || provider == AiProvider.OFFLINE_ONLY) continue;
      String json;
      switch(provider) {
        case CLAUDE: json="{\"content\":[{\"type\":\"text\",\"text\":\"ok\"}]}";break;
        case OLLAMA: json="{\"message\":{\"content\":\"ok\"}}";break;
        case GEMINI: json="{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"ok\"}]}}]}";break;
        default: json="{\"choices\":[{\"message\":{\"content\":\"ok\"}}]}";
      }
      if(!"ok".equals(Model.extractResponse(provider,new com.google.gson.JsonParser().parse(json).getAsJsonObject())))throw new AssertionError(provider);
      try { Model.extractResponse(provider,new com.google.gson.JsonObject()); throw new AssertionError(provider); }
      catch (Model.Failure expected) {}
      count++;
    }
    System.out.println(count+" provider response fixtures OK");
    HttpServer server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
    server.createContext("/", exchange->{
      String path=exchange.getRequestURI().getPath();
      String response=path.equals("/bad")?"<html>":path.equals("/fail")?"{\"error\":\"secret\"}":"{\"choices\":[{\"message\":{\"content\":\"ok\"}}]}";
      if(!"POST".equals(exchange.getRequestMethod()) || !"application/json".equals(exchange.getRequestHeaders().getFirst("Accept")))response="fail";
      byte[] bytes=response.getBytes(StandardCharsets.UTF_8);
      exchange.sendResponseHeaders(path.equals("/401")?401:200,bytes.length);
      exchange.getResponseBody().write(bytes);exchange.close();
    });
    server.start();
    try {
      for(String path:new String[]{"/ok","/bad","/fail","/401"}){
        Model m=new Model(AiProvider.LM,"http://127.0.0.1:"+server.getAddress().getPort()+path,"test","");
        try {String answer=m.complete("test",null); if(!path.equals("/ok") || !answer.equals("ok"))throw new AssertionError(answer);}
        catch(IOException ex){if(path.equals("/ok") || ex.getMessage().contains("secret"))throw ex;}
      }
      System.out.println("provider OK");
    } finally {server.stop(0);}
 }
}

