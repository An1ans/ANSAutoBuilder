package com.ans.autobuilder.license;

import cpw.mods.fml.common.FMLLog;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.TimeZone;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;

/**
 * ANS AutoBuilder — All Rights Reserved (c) 2026 An1ans.
 * Official & ONLY authorized project: https://pfp-project.com
 * Verified via per-build signed RSA-2048 (SHA256withRSA) token.
 * Public key is generated at build time into /assets/ansautobuilder/license.pub.
 */
public final class LicenseGuard {
   public static final String OWNER = "An1ans";
   public static final String DISCORD_ID = "380353343710822401";
   public static final String DISCORD_URL = "https://discord.com/users/380353343710822401";
   public static final String ALLOWED_PROJECT = "pfp-project.com";
   public static final String DEFAULT_WATERMARK = "An1ans56";
   public static final String TOKEN_FILE_PATH = "config/ans_license.token";
   public static final String TOKEN_ENV_VAR = "ANS_LICENSE_TOKEN";
   public static final String PUBLIC_KEY_RESOURCE = "/assets/ansautobuilder/license.pub";

   private static volatile Boolean cachedServerAllowed = null;
   private static volatile String cachedBuildId = null;
   private static volatile boolean loggedUnauthorized = false;
   private static volatile long lastPlayerNotifyMs = 0L;

   private LicenseGuard() {
   }

   public static String getBuildId() {
      String id = cachedBuildId;
      if (id != null) {
         return id;
      }
      String found = DEFAULT_WATERMARK;
      try (InputStream is = LicenseGuard.class.getResourceAsStream("/assets/ansautobuilder/build.meta")) {
         if (is != null) {
            try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
               String line;
               while ((line = br.readLine()) != null) {
                  if (line.startsWith("buildId=")) {
                     String val = line.substring("buildId=".length()).trim();
                     if (!val.isEmpty()) {
                        found = val;
                        break;
                     }
                  }
               }
            }
         }
      } catch (Throwable err) {
         FMLLog.warning("[ANS License] Failed to read build.meta: %s", err.getClass().getSimpleName());
      }
      cachedBuildId = found;
      return found;
   }

   public static boolean verifyServer(MinecraftServer server) {
      if (server == null) {
         return true;
      }
      Boolean cached = cachedServerAllowed;
      if (cached != null) {
         return cached;
      }
      boolean allowed = checkServerInternal(server);
      cachedServerAllowed = allowed;
      if (!allowed && !loggedUnauthorized) {
         loggedUnauthorized = true;
         FMLLog.warning(
            "[ANS License] Valid signed token not found! Put your build's token in %s or env %s (buildId=%s). Server auto-building disabled.",
            TOKEN_FILE_PATH,
            TOKEN_ENV_VAR,
            getBuildId()
         );
      } else if (allowed) {
         FMLLog.info("[ANS License] Authorized via RSA-2048 signed token for %s (owner=%s, buildId=%s).", ALLOWED_PROJECT, OWNER, getBuildId());
      }
      return allowed;
   }

   private static boolean checkServerInternal(MinecraftServer server) {
      // Allow singleplayer / integrated server for local testing
      if (!server.isDedicatedServer()) {
         return true;
      }
      String token = loadToken();
      if (token == null || token.isEmpty()) {
         return false;
      }
      return verifySignedToken(token, server);
   }

   private static String loadPublicKeyBase64() {
      try (InputStream is = LicenseGuard.class.getResourceAsStream(PUBLIC_KEY_RESOURCE)) {
         if (is == null) {
            FMLLog.warning("[ANS License] Public key resource missing: %s", PUBLIC_KEY_RESOURCE);
            return null;
         }
         try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
               String t = line.trim();
               if (!t.isEmpty() && !t.startsWith("-----") && !t.startsWith("#")) {
                  sb.append(t);
               }
            }
            return sb.length() > 0 ? sb.toString() : null;
         }
      } catch (Throwable err) {
         FMLLog.warning("[ANS License] Failed reading public key resource: %s", err.getClass().getSimpleName());
         return null;
      }
   }

   private static String loadToken() {
      String env = System.getenv(TOKEN_ENV_VAR);
      if (env != null && !env.trim().isEmpty()) {
         return env.trim();
      }
      File tokenFile = new File(TOKEN_FILE_PATH);
      if (tokenFile.isFile() && tokenFile.length() > 0L && tokenFile.length() <= 4096L) {
         try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(tokenFile), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
               String t = line.trim();
               if (!t.isEmpty() && !t.startsWith("#")) {
                  return t;
               }
            }
         } catch (Throwable err) {
            FMLLog.warning("[ANS License] Failed reading %s: %s", TOKEN_FILE_PATH, err.getClass().getSimpleName());
         }
      }
      return null;
   }

   private static boolean verifySignedToken(String token, MinecraftServer server) {
      try {
         String pubB64 = loadPublicKeyBase64();
         if (pubB64 == null) {
            return false;
         }

         int dot = token.indexOf('.');
         if (dot <= 0 || dot >= token.length() - 1 || token.indexOf('.', dot + 1) >= 0) {
            FMLLog.warning("[ANS License] Invalid token format.");
            return false;
         }
         byte[] payloadBytes = Base64.getUrlDecoder().decode(token.substring(0, dot));
         byte[] sigBytes = Base64.getUrlDecoder().decode(token.substring(dot + 1));

         byte[] keyBytes = Base64.getDecoder().decode(pubB64);
         PublicKey pubKey = KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(keyBytes));

         Signature verifier = Signature.getInstance("SHA256withRSA");
         verifier.initVerify(pubKey);
         verifier.update(payloadBytes);
         if (!verifier.verify(sigBytes)) {
            FMLLog.warning("[ANS License] Token signature verification failed.");
            return false;
         }

         String payload = new String(payloadBytes, StandardCharsets.UTF_8);
         String[] parts = payload.split("\\|");
         if (parts.length != 4) {
            FMLLog.warning("[ANS License] Token payload has unexpected format.");
            return false;
         }
         String project = parts[0].trim();
         String owner = parts[1].trim();
         String boundIp = parts[2].trim();
         String expires = parts[3].trim();

         if (!ALLOWED_PROJECT.equalsIgnoreCase(project) || !OWNER.equals(owner)) {
            FMLLog.warning("[ANS License] Token project/owner mismatch.");
            return false;
         }

         if (!"*".equals(boundIp)) {
            String serverIp = server.getServerHostname();
            if (serverIp == null || !boundIp.equalsIgnoreCase(serverIp.trim())) {
               FMLLog.warning("[ANS License] Token IP binding mismatch (expected=%s).", boundIp);
               return false;
            }
         }

         SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
         sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
         Date expiryDate = sdf.parse(expires);
         long endOfDayMs = expiryDate.getTime() + 86399999L;
         if (System.currentTimeMillis() > endOfDayMs) {
            FMLLog.warning("[ANS License] Token expired on %s.", expires);
            return false;
         }

         return true;
      } catch (Throwable err) {
         FMLLog.warning("[ANS License] Token verification error: %s", err.getClass().getSimpleName());
         return false;
      }
   }

   public static void notifyPlayersOnce(MinecraftServer server) {
      if (server == null || server.getConfigurationManager() == null) {
         return;
      }
      long now = System.currentTimeMillis();
      if (now - lastPlayerNotifyMs < 30000L) {
         return;
      }
      lastPlayerNotifyMs = now;
      String msg = "§c[ANS AutoBuilder]§f Не знайдено або недійсний підписаний токен ліцензії (" + TOKEN_FILE_PATH + "). Автобудування вимкнено.";
      try {
         for (Object obj : server.getConfigurationManager().playerEntityList) {
            if (obj instanceof EntityPlayerMP) {
               ((EntityPlayerMP)obj).addChatMessage(new ChatComponentText(msg));
            }
         }
      } catch (Throwable err) {
         FMLLog.warning("[ANS License] Failed notifying players: %s", err.getClass().getSimpleName());
      }
   }

   public static String sha256File(File file) {
      try (FileInputStream fis = new FileInputStream(file)) {
         MessageDigest md = MessageDigest.getInstance("SHA-256");
         byte[] buf = new byte[8192];
         int n;
         while ((n = fis.read(buf)) > 0) {
            md.update(buf, 0, n);
         }
         StringBuilder sb = new StringBuilder(64);
         for (byte b : md.digest()) {
            sb.append(String.format("%02x", b & 0xFF));
         }
         return sb.toString();
      } catch (Throwable err) {
         return "";
      }
   }
}
