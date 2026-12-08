// Experiment 10b: TCP Berkeley Sockets for Hello Message and File Transfer
//
// Problem Statement:
// To implement client-server communication using TCP Berkeley sockets for exchanging
// b. File Transfer
// File: ServerTCP.java

// Source code is decompiled from a .class file using FernFlower decompiler (from Intellij IDEA).
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class ServerTCP {
   public ServerTCP() {
   }

   public static void main(String[] var0) {
      try {
         ServerSocket var1 = new ServerSocket(3333);
         System.out.println("=================================================");
         System.out.println("    DOCUMENT & TEXT FILE TRANSFER SERVER (TCP)");
         System.out.println("=================================================");
         System.out.println("Server listening on port 3333...");




         System.out.println("Allowed formats: .txt, .pdf, .docx, .doc, .csv, .md, .log, .rtf");
         System.out.println("Blocked formats: Images, Videos, Audio, Executables");
         System.out.println("Waiting for client connection...\n");
         Socket var2 = var1.accept();
         System.out.println("Client connected from: " + var2.getInetAddress() + "\n");
         DataInputStream var3 = new DataInputStream(var2.getInputStream());
         DataOutputStream var4 = new DataOutputStream(var2.getOutputStream());

         while(true) {
            String var5 = var3.readUTF();
            if (var5 == null || var5.trim().equalsIgnoreCase("stop")) {
               System.out.println("\nClient requested termination ('stop'). Closing connection...");
               var3.close();
               var4.close();
               var2.close();
               var1.close();
               System.out.println("Server shut down successfully.");
               break;
            }

            System.out.println("Client requested file: " + var5);
            if (!isDocumentOrTextFile(var5)) {
               System.out.println("[REJECTED] '" + var5 + "' is not a supported document/text format.");
               System.out.println("           (Images, audio, video, and executable binaries are blocked)");
               var4.writeUTF("UNSUPPORTED_TYPE");
               var4.flush();
            } else {
               File var6 = new File(var5);
               if (var6.exists() && !var6.isDirectory()) {
                  long var7 = var6.length();
                  System.out.println("File found (" + var7 + " bytes). Sending metadata to client...");
                  var4.writeUTF("FILE_FOUND");
                  var4.writeLong(var7);
                  var4.flush();
                  FileInputStream var9 = new FileInputStream(var6);
                  byte[] var10 = new byte[4096];

                  int var11;
                  long var12;
                  for(var12 = 0L; (var11 = var9.read(var10)) != -1; var12 += (long)var11) {
                     var4.write(var10, 0, var11);
                  }

                  var4.flush();
                  var9.close();




                  System.out.println("File '" + var5 + "' transferred successfully (" + var12 + " bytes sent).\n");
               } else {
                  System.out.println("File '" + var5 + "' not found on server.");
                  var4.writeUTF("FILE_NOT_FOUND");
                  var4.flush();
               }
            }
         }
      } catch (Exception var14) {
         System.out.println("Server Error: " + var14.getMessage());
      }

   }

   private static boolean isDocumentOrTextFile(String var0) {
      String var1 = var0.toLowerCase().trim();
      String[] var2 = new String[]{".mp3", ".wav", ".aac", ".flac", ".ogg", ".wma", ".m4a", ".mp4", ".mkv", ".avi",
".mov", ".wmv", ".flv", ".webm", ".3gp", ".jpg", ".jpeg", ".png", ".gif", ".bmp", ".webp", ".svg", ".tiff", ".ico",
".exe", ".bin", ".iso", ".dll", ".zip", ".rar", ".7z", ".tar", ".gz", ".apk"};

      for(String var6 : var2) {
         if (var1.endsWith(var6)) {
            return false;
         }
      }

      String[] var8 = new String[]{".txt", ".pdf", ".docx", ".doc", ".rtf", ".odt", ".csv", ".tsv", ".md", ".log", ".json",
".xml", ".html"};

      for(String var7 : var8) {
         if (var1.endsWith(var7)) {
            return true;
         }
      }

      return false;
   }
}
