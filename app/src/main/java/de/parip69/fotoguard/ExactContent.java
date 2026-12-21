package de.parip69.fotoguard;
import java.io.*;
import java.security.*;
import java.util.Arrays;

public final class ExactContent {
    private ExactContent() {}
    public static String sha256(InputStream in) throws IOException {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] buf = new byte[65536]; int n;
            while ((n = in.read(buf)) != -1) {
                if (Thread.currentThread().isInterrupted()) throw new InterruptedIOException();
                if (n > 0) md.update(buf, 0, n);
            }
            StringBuilder sb = new StringBuilder();
            for (byte b : md.digest()) sb.append(String.format("%02x", b & 255));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
    private static int fill(InputStream in, byte[] b) throws IOException {
        int count=0;
        while (count<b.length) {
            if (Thread.currentThread().isInterrupted()) throw new InterruptedIOException();
            int n=in.read(b,count,b.length-count);
            if(n<0) break;
            if(n==0){ int single=in.read(); if(single<0) break; b[count++]=(byte)single; }
            else count+=n;
        }
        return count;
    }
    public static boolean equal(InputStream a, InputStream b) throws IOException {
        byte[] x=new byte[65536], y=new byte[65536];
        while(true){
            int n=fill(a,x), m=fill(b,y);
            if(n!=m) return false;
            if(n==0) return true;
            if(!Arrays.equals(x,0,n,y,0,m)) return false;
        }
    }
}
