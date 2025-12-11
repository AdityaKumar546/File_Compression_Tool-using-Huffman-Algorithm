import java.io.*;
import java.util.*;
import java.util.zip.*;

class HuffmanNode implements Comparable<HuffmanNode> {
    int frequency;
    byte data;
    HuffmanNode left, right;
    
    public HuffmanNode(byte data, int frequency) {
        this.data = data;
        this.frequency = frequency;
    }
    
    public HuffmanNode(int frequency, HuffmanNode left, HuffmanNode right) {
        this.frequency = frequency;
        this.left = left;
        this.right = right;
    }
    
    @Override
    public int compareTo(HuffmanNode other) {
        return this.frequency - other.frequency;
    }
    
    public boolean isLeaf() {
        return left == null && right == null;
    }
}

public class HybridHuffmanCompressor {
    
    private int compressionLevel;
    private HuffmanCompressorApp progressCallback;
    
    public HybridHuffmanCompressor(HuffmanCompressorApp callback) {
        this.progressCallback = callback;
    }
    
    public void compress(String inputPath, String outputPath, int compressionLevel) throws IOException {
        this.compressionLevel = compressionLevel;
        
        updateProgress(15);
        byte[] fileBytes = readFile(inputPath);
        
        updateProgress(25);
        byte[] processedBytes = applyPreCompression(fileBytes);
        
        updateProgress(35);
        Map<Byte, Integer> frequencyMap = buildFrequencyMap(processedBytes);
        
        updateProgress(45);
        HuffmanNode root = buildHuffmanTree(frequencyMap);
        
        updateProgress(55);
        Map<Byte, String> huffmanCodes = new HashMap<>();
        generateCodes(root, "", huffmanCodes);
        
        updateProgress(65);
        byte[] finalCompressed = applyHybridCompression(processedBytes, huffmanCodes);
        
        updateProgress(80);
        writeCompressedFile(processedBytes, finalCompressed, huffmanCodes, frequencyMap, 
                          outputPath, fileBytes.length);
        
        updateProgress(95);
    }
    
    public void decompress(String inputPath, String outputPath) throws IOException {
        try (DataInputStream dis = new DataInputStream(
                new BufferedInputStream(new FileInputStream(inputPath)))) {
            
            updateProgress(15);
            int originalFileLength = dis.readInt();
            int compressionLevel = dis.readInt();
            this.compressionLevel = compressionLevel;
            
            updateProgress(25);
            int mapSize = dis.readInt();
            Map<Byte, Integer> frequencyMap = new HashMap<>();
            
            for (int i = 0; i < mapSize; i++) {
                byte key = dis.readByte();
                int value = dis.readInt();
                frequencyMap.put(key, value);
            }
            
            updateProgress(35);
            HuffmanNode root = buildHuffmanTree(frequencyMap);
            
            updateProgress(45);
            int compressedLength = dis.readInt();
            byte[] compressedData = new byte[compressedLength];
            dis.readFully(compressedData);
            
            int processedLength = dis.readInt();
            
            updateProgress(55);
            byte[] huffmanCompressed = applyHybridDecompression(compressedData);
            
            updateProgress(65);
            StringBuilder bits = new StringBuilder();
            for (byte b : huffmanCompressed) {
                String byteBits = String.format("%8s", Integer.toBinaryString(b & 0xFF))
                                      .replace(' ', '0');
                bits.append(byteBits);
            }
            
            updateProgress(75);
            List<Byte> decodedBytes = decode(root, bits.toString(), processedLength);
            
            updateProgress(85);
            byte[] originalBytes = reversePreCompression(listToArray(decodedBytes), originalFileLength);
            
            updateProgress(92);
            try (FileOutputStream fos = new FileOutputStream(outputPath)) {
                fos.write(originalBytes);
            }
            updateProgress(98);
        }
    }
    
    private void updateProgress(int progress) {
        if (progressCallback != null) {
            progressCallback.updateProgress(progress);
        }
    }
    
    private byte[] applyPreCompression(byte[] data) throws IOException {
        if (compressionLevel <= 3) {
            return data;
        } else if (compressionLevel <= 6) {
            return applyRLE(data);
        } else {
            return applyAdvancedCompression(data);
        }
    }
    
    private byte[] applyRLE(byte[] data) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        
        int i = 0;
        while (i < data.length) {
            byte current = data[i];
            int count = 1;
            
            while (i + count < data.length && data[i + count] == current && count < 255) {
                count++;
            }
            
            if (count > 3) {
                baos.write((byte) 0xFF);
                baos.write(current);
                baos.write((byte) count);
                i += count;
            } else {
                baos.write(current);
                i++;
            }
        }
        
        return baos.toByteArray();
    }
    
    private byte[] applyAdvancedCompression(byte[] data) throws IOException {
        byte[] deltaEncoded = new byte[data.length];
        deltaEncoded[0] = data[0];
        
        for (int i = 1; i < data.length; i++) {
            deltaEncoded[i] = (byte) (data[i] - data[i - 1]);
        }
        
        return applyRLE(deltaEncoded);
    }
    
    private byte[] applyHybridCompression(byte[] processedBytes, Map<Byte, String> huffmanCodes) 
            throws IOException {
        
        StringBuilder encodedData = new StringBuilder();
        for (byte b : processedBytes) {
            encodedData.append(huffmanCodes.get(b));
        }
        
        int paddingLength = 8 - (encodedData.length() % 8);
        if (paddingLength != 8) {
            for (int i = 0; i < paddingLength; i++) {
                encodedData.append('0');
            }
        }
        
        byte[] huffmanBytes = new byte[encodedData.length() / 8];
        for (int i = 0; i < huffmanBytes.length; i++) {
            String byteString = encodedData.substring(i * 8, (i + 1) * 8);
            huffmanBytes[i] = (byte) Integer.parseInt(byteString, 2);
        }
        
        if (compressionLevel >= 7) {
            return applyDeflateCompression(huffmanBytes);
        }
        
        return huffmanBytes;
    }
    
    private byte[] applyDeflateCompression(byte[] data) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        
        int deflateLevel = Math.min(9, (compressionLevel - 6) * 2);
        
        try (DeflaterOutputStream dos = new DeflaterOutputStream(baos, 
                new Deflater(deflateLevel))) {
            dos.write(data);
        }
        
        return baos.toByteArray();
    }
    
    private byte[] applyHybridDecompression(byte[] compressedData) throws IOException {
        if (compressionLevel >= 7) {
            return applyInflateDecompression(compressedData);
        }
        return compressedData;
    }
    
    private byte[] applyInflateDecompression(byte[] data) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        
        try (InflaterInputStream iis = new InflaterInputStream(
                new ByteArrayInputStream(data))) {
            byte[] buffer = new byte[1024];
            int len;
            while ((len = iis.read(buffer)) > 0) {
                baos.write(buffer, 0, len);
            }
        }
        
        return baos.toByteArray();
    }
    
    private byte[] reversePreCompression(byte[] data, int originalLength) {
        if (compressionLevel <= 3) {
            return data;
        } else if (compressionLevel <= 6) {
            return reverseRLE(data);
        } else {
            byte[] afterRLE = reverseRLE(data);
            return reverseDeltaEncoding(afterRLE);
        }
    }
    
    private byte[] reverseRLE(byte[] data) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        
        int i = 0;
        while (i < data.length) {
            if (data[i] == (byte) 0xFF && i + 2 < data.length) {
                byte value = data[i + 1];
                int count = data[i + 2] & 0xFF;
                
                for (int j = 0; j < count; j++) {
                    baos.write(value);
                }
                i += 3;
            } else {
                baos.write(data[i]);
                i++;
            }
        }
        
        return baos.toByteArray();
    }
    
    private byte[] reverseDeltaEncoding(byte[] data) {
        byte[] original = new byte[data.length];
        original[0] = data[0];
        
        for (int i = 1; i < data.length; i++) {
            original[i] = (byte) (original[i - 1] + data[i]);
        }
        
        return original;
    }
    
    private void writeCompressedFile(byte[] processedBytes, byte[] finalCompressed,
                                     Map<Byte, String> huffmanCodes, Map<Byte, Integer> frequencyMap,
                                     String outputPath, int originalLength) throws IOException {
        
        try (DataOutputStream dos = new DataOutputStream(
                new BufferedOutputStream(new FileOutputStream(outputPath)))) {
            
            dos.writeInt(originalLength);
            dos.writeInt(compressionLevel);
            
            dos.writeInt(frequencyMap.size());
            for (Map.Entry<Byte, Integer> entry : frequencyMap.entrySet()) {
                dos.writeByte(entry.getKey());
                dos.writeInt(entry.getValue());
            }
            
            dos.writeInt(finalCompressed.length);
            dos.write(finalCompressed);
            
            dos.writeInt(processedBytes.length);
        }
    }
    
    private byte[] readFile(String path) throws IOException {
        try (FileInputStream fis = new FileInputStream(path)) {
            return fis.readAllBytes();
        }
    }
    
    private Map<Byte, Integer> buildFrequencyMap(byte[] data) {
        Map<Byte, Integer> frequencyMap = new HashMap<>();
        for (byte b : data) {
            frequencyMap.put(b, frequencyMap.getOrDefault(b, 0) + 1);
        }
        return frequencyMap;
    }
    
    private HuffmanNode buildHuffmanTree(Map<Byte, Integer> frequencyMap) {
        PriorityQueue<HuffmanNode> pq = new PriorityQueue<>();
        
        for (Map.Entry<Byte, Integer> entry : frequencyMap.entrySet()) {
            pq.offer(new HuffmanNode(entry.getKey(), entry.getValue()));
        }
        
        while (pq.size() > 1) {
            HuffmanNode left = pq.poll();
            HuffmanNode right = pq.poll();
            HuffmanNode parent = new HuffmanNode(left.frequency + right.frequency, left, right);
            pq.offer(parent);
        }
        
        return pq.poll();
    }
    
    private void generateCodes(HuffmanNode node, String code, Map<Byte, String> huffmanCodes) {
        if (node == null) return;
        
        if (node.isLeaf()) {
            huffmanCodes.put(node.data, code.isEmpty() ? "0" : code);
            return;
        }
        
        generateCodes(node.left, code + "0", huffmanCodes);
        generateCodes(node.right, code + "1", huffmanCodes);
    }
    
    private List<Byte> decode(HuffmanNode root, String encodedData, int originalLength) {
        List<Byte> decodedBytes = new ArrayList<>();
        HuffmanNode current = root;
        
        for (int i = 0; i < encodedData.length() && decodedBytes.size() < originalLength; i++) {
            current = encodedData.charAt(i) == '0' ? current.left : current.right;
            
            if (current.isLeaf()) {
                decodedBytes.add(current.data);
                current = root;
            }
        }
        
        return decodedBytes;
    }
    
    private byte[] listToArray(List<Byte> list) {
        byte[] array = new byte[list.size()];
        for (int i = 0; i < list.size(); i++) {
            array[i] = list.get(i);
        }
        return array;
    }
}
