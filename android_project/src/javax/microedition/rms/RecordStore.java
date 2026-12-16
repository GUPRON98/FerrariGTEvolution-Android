package javax.microedition.rms;

import android.content.Context;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import javax.microedition.midlet.MIDlet;

public class RecordStore {
    private final String name;
    private final List<byte[]> records = new ArrayList<>();

    private RecordStore(String name) {
        this.name = name;
        load();
    }

    private File getFile() {
        Context ctx = MIDlet.sActivity;
        File dir = (ctx != null) ? ctx.getFilesDir() : new File("/data/local/tmp");
        return new File(dir, "rms_" + name.replaceAll("[^a-zA-Z0-9_.-]", "_") + ".dat");
    }

    private void load() {
        File f = getFile();
        if (!f.exists()) return;
        try (DataInputStream dis = new DataInputStream(new FileInputStream(f))) {
            int count = dis.readInt();
            for (int i = 0; i < count; i++) {
                int len = dis.readInt();
                if (len < 0) {
                    records.add(null);
                } else {
                    byte[] b = new byte[len];
                    dis.readFully(b);
                    records.add(b);
                }
            }
        } catch (Exception ignored) {}
    }

    private void save() {
        File f = getFile();
        try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(f))) {
            dos.writeInt(records.size());
            for (byte[] b : records) {
                if (b == null) {
                    dos.writeInt(-1);
                } else {
                    dos.writeInt(b.length);
                    dos.write(b);
                }
            }
        } catch (Exception ignored) {}
    }

    public static RecordStore openRecordStore(String recordStoreName, boolean createIfNecessary) throws Exception {
        RecordStore rs = new RecordStore(recordStoreName);
        if (!createIfNecessary && rs.records.isEmpty() && !rs.getFile().exists()) {
            throw new Exception("RecordStore not found: " + recordStoreName);
        }
        return rs;
    }

    public static void deleteRecordStore(String recordStoreName) throws Exception {
        RecordStore rs = new RecordStore(recordStoreName);
        rs.getFile().delete();
    }

    public void closeRecordStore() {}

    public int getNumRecords() {
        int c = 0;
        for (byte[] b : records) if (b != null) c++;
        return c;
    }

    public int addRecord(byte[] data, int offset, int numBytes) {
        byte[] copy = new byte[numBytes];
        if (data != null && numBytes > 0) System.arraycopy(data, offset, copy, 0, numBytes);
        records.add(copy);
        save();
        return records.size();
    }

    public void setRecord(int recordId, byte[] newData, int offset, int numBytes) throws Exception {
        int idx = recordId - 1;
        while (records.size() <= idx) records.add(null);
        byte[] copy = new byte[numBytes];
        if (newData != null && numBytes > 0) System.arraycopy(newData, offset, copy, 0, numBytes);
        records.set(idx, copy);
        save();
    }

    public byte[] getRecord(int recordId) throws Exception {
        int idx = recordId - 1;
        if (idx < 0 || idx >= records.size() || records.get(idx) == null) {
            throw new Exception("Invalid recordId: " + recordId);
        }
        byte[] b = records.get(idx);
        byte[] copy = new byte[b.length];
        System.arraycopy(b, 0, copy, 0, b.length);
        return copy;
    }

    public int getRecordSize(int recordId) throws Exception {
        return getRecord(recordId).length;
    }
}
