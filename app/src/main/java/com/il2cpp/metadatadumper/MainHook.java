package com.il2cpp.metadatadumper;

import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.RandomAccessFile;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class MainHook implements IXposedHookLoadPackage {
    
    private static final String TAG = "Il2CppMetadataDumper";
    private static final String TARGET_PACKAGE = "com.scopely.monopolygo";
    private static final String LIB_IL2CPP = "libil2cpp.so";
    
    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        if (!lpparam.packageName.equals(TARGET_PACKAGE)) {
            return;
        }
        
        Log.d(TAG, "Hooked into " + TARGET_PACKAGE);
        
        // Hook System.loadLibrary to catch when libil2cpp.so is loaded
        Class<?> runtimeClass = Runtime.class;
        XposedHelpers.findAndHookMethod(
            runtimeClass,
            "loadLibrary0",
            Class.class,
            String.class,
            new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                    String libName = (String) param.args[1];
                    if (libName != null && libName.contains("il2cpp")) {
                        Log.d(TAG, "libil2cpp.so loaded, attempting to dump metadata...");
                        new Thread(() -> {
                            try {
                                Thread.sleep(2000); // Wait for initialization
                                dumpMetadata();
                            } catch (Exception e) {
                                Log.e(TAG, "Error dumping metadata", e);
                            }
                        }).start();
                    }
                }
            }
        );
    }
    
    private void dumpMetadata() {
        try {
            Log.d(TAG, "Starting metadata dump...");
            
            // Find libil2cpp.so base address
            long baseAddress = findLibraryBase(LIB_IL2CPP);
            if (baseAddress == 0) {
                Log.e(TAG, "Could not find libil2cpp.so base address");
                return;
            }
            
            Log.d(TAG, "libil2cpp.so base: 0x" + Long.toHexString(baseAddress));
            
            // Search for s_GlobalMetadata symbol
            long metadataAddress = findGlobalMetadata(baseAddress);
            if (metadataAddress == 0) {
                Log.e(TAG, "Could not find s_GlobalMetadata");
                return;
            }
            
            Log.d(TAG, "Found s_GlobalMetadata at: 0x" + Long.toHexString(metadataAddress));
            
            // Read metadata pointer
            ByteBuffer buffer = ByteBuffer.allocate(8);
            buffer.order(ByteOrder.LITTLE_ENDIAN);
            readMemory(metadataAddress, buffer.array(), 8);
            long metadataDataAddress = buffer.getLong(0);
            
            Log.d(TAG, "Metadata data at: 0x" + Long.toHexString(metadataDataAddress));
            
            // Read metadata header
            byte[] header = new byte[16];
            readMemory(metadataDataAddress, header, 16);
            
            ByteBuffer headerBuffer = ByteBuffer.wrap(header);
            headerBuffer.order(ByteOrder.LITTLE_ENDIAN);
            int sanity = headerBuffer.getInt(0);
            int version = headerBuffer.getInt(4);
            
            if (sanity != 0xFAB11BAF) {
                Log.e(TAG, "Invalid metadata sanity: 0x" + Integer.toHexString(sanity));
                return;
            }
            
            Log.d(TAG, "Metadata version: " + version);
            
            // Read metadata size
            int metadataSize = 50 * 1024 * 1024; // Default 50MB
            if (version >= 24) {
                metadataSize = headerBuffer.getInt(8);
                Log.d(TAG, "Metadata size from header: " + metadataSize + " bytes");
            }
            
            // Dump metadata
            byte[] metadataBytes = new byte[metadataSize];
            readMemory(metadataDataAddress, metadataBytes, metadataSize);
            
            // Save to file
            File outputFile = new File("/sdcard/global-metadata.dat");
            FileOutputStream fos = new FileOutputStream(outputFile);
            fos.write(metadataBytes);
            fos.close();
            
            Log.d(TAG, "SUCCESS! Metadata dumped to: " + outputFile.getAbsolutePath());
            Log.d(TAG, "Size: " + (metadataSize / 1024 / 1024) + " MB");
            
        } catch (Exception e) {
            Log.e(TAG, "Error in dumpMetadata", e);
        }
    }
    
    private long findLibraryBase(String libName) {
        try {
            RandomAccessFile mapsFile = new RandomAccessFile("/proc/self/maps", "r");
            String line;
            while ((line = mapsFile.readLine()) != null) {
                if (line.contains(libName) && line.contains("r-xp")) {
                    String[] parts = line.split("-");
                    if (parts.length > 0) {
                        mapsFile.close();
                        return Long.parseLong(parts[0].trim(), 16);
                    }
                }
            }
            mapsFile.close();
        } catch (Exception e) {
            Log.e(TAG, "Error finding library base", e);
        }
        return 0;
    }
    
    private long findGlobalMetadata(long baseAddress) {
        try {
            // Search for s_GlobalMetadata in .data section
            // This is a simplified search - real implementation would parse ELF
            RandomAccessFile mapsFile = new RandomAccessFile("/proc/self/maps", "r");
            String line;
            while ((line = mapsFile.readLine()) != null) {
                if (line.contains(LIB_IL2CPP) && line.contains("rw-p")) {
                    String[] parts = line.split("\\s+");
                    String[] range = parts[0].split("-");
                    long start = Long.parseLong(range[0], 16);
                    long end = Long.parseLong(range[1], 16);
                    
                    // Search for metadata pointer signature
                    for (long addr = start; addr < end; addr += 8) {
                        try {
                            byte[] data = new byte[8];
                            readMemory(addr, data, 8);
                            ByteBuffer bb = ByteBuffer.wrap(data);
                            bb.order(ByteOrder.LITTLE_ENDIAN);
                            long ptr = bb.getLong();
                            
                            // Check if this points to metadata (signature check)
                            if (ptr > 0 && ptr < 0x7FFFFFFFFFFFL) {
                                byte[] sig = new byte[4];
                                readMemory(ptr, sig, 4);
                                ByteBuffer sigBuf = ByteBuffer.wrap(sig);
                                sigBuf.order(ByteOrder.LITTLE_ENDIAN);
                                if (sigBuf.getInt() == 0xFAB11BAF) {
                                    mapsFile.close();
                                    return addr;
                                }
                            }
                        } catch (Exception ignored) {
                        }
                    }
                }
            }
            mapsFile.close();
        } catch (Exception e) {
            Log.e(TAG, "Error finding s_GlobalMetadata", e);
        }
        return 0;
    }
    
    private void readMemory(long address, byte[] buffer, int size) throws Exception {
        // Use /proc/self/mem to read memory
        RandomAccessFile memFile = new RandomAccessFile("/proc/self/mem", "r");
        memFile.seek(address);
        memFile.read(buffer, 0, size);
        memFile.close();
    }
}
