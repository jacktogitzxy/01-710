package com.zxy.client710.upload;

import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.util.Log;


import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class AudioRecorder {

    private AudioRecord audioRecord;
    private int bufferSize;
    private Thread recordingThread;
    private boolean isRecording;

    public void startRecording(File file) throws IOException {
        bufferSize = AudioRecord.getMinBufferSize(44100,
                AudioFormat.CHANNEL_IN_STEREO,
                AudioFormat.ENCODING_PCM_16BIT);
        audioRecord = new AudioRecord(MediaRecorder.AudioSource.MIC, 44100,
                AudioFormat.CHANNEL_IN_STEREO,
                AudioFormat.ENCODING_PCM_16BIT, bufferSize);

        isRecording = true;
        audioRecord.startRecording();
        recordingThread = new Thread(new Runnable() {
            @Override
            public void run() {
                writeMicDataToFile(file);
            }
        }, "AudioRecorderThread");
        recordingThread.start();
    }

    private void writeMicDataToFile(File file) {
        byte[] buffer = new byte[bufferSize];
        try {
            FileOutputStream outputStream = new FileOutputStream(file);
            int read = 0;
            while (isRecording) {
                read = audioRecord.read(buffer, 0, bufferSize);
                Log.i("audioRecord","录音大小："+read);
                outputStream.write(buffer, 0, read);
            }
            outputStream.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void stopRecording() {
        audioRecord.stop();
        isRecording = false;
        if (recordingThread != null) {
            recordingThread.interrupt();
        }
        if (audioRecord != null) {
            audioRecord.stop();
            audioRecord.release();
            audioRecord = null;
        }
    }
}