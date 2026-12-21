import de.parip69.fotoguard.ExactContent;
import java.io.*;
import java.util.*;
public class ExactContentTest {
    static ByteArrayInputStream in(byte[] x){ return new ByteArrayInputStream(x); }
    static void check(boolean b,String s){ if(!b)throw new AssertionError(s);System.out.println("PASS "+s); }
    public static void main(String[] args)throws Exception{
        byte[] x="abc".getBytes(), y="abd".getBytes();
        check(ExactContent.sha256(in(x)).equals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"),"known SHA-256");
        check(!ExactContent.sha256(in(x)).equals(ExactContent.sha256(in(y))),"same size, different bytes");
        check(ExactContent.equal(in(x),in(x)),"identical content");
        check(!ExactContent.equal(in(x),in(y)),"different bytes");
        check(!ExactContent.equal(in(x),in(new byte[0])),"different length");
        check(ExactContent.equal(in(new byte[0]),in(new byte[0])),"empty file");
        byte[] large=new byte[200000]; new Random(42).nextBytes(large);
        check(ExactContent.equal(in(large),in(large)),"multiple read buffers");
        byte[] different=large.clone(); different[199999]^=1;
        check(!ExactContent.equal(in(large),in(different)),"last byte changed");
        InputStream chunked=new FilterInputStream(in(large)){public int read(byte[] b,int o,int l)throws IOException{return super.read(b,o,Math.min(l,19));}};
        check(ExactContent.equal(in(large),chunked),"different stream chunk sizes");
    }
}
