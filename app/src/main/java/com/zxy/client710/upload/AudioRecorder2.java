package com.zxy.client710.upload;

import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Build;
import android.util.Log;

import androidx.annotation.RequiresApi;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class AudioRecorder2 {

    private MediaRecorder audioRecord;
    private int bufferSize;
    private Thread recordingThread;
    private boolean isRecording;

    @RequiresApi(api = Build.VERSION_CODES.O)
    public void startRecording(File file) throws IOException {
        audioRecord = new MediaRecorder();
        audioRecord.setAudioSource(MediaRecorder.AudioSource.MIC);
        audioRecord.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
        audioRecord.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
        audioRecord.setOutputFile(file);
        try{
            audioRecord.prepare();
            audioRecord.start();
        }catch (Exception e){
            e.printStackTrace();
        }

    }



    public void stopRecording() {
      audioRecord.stop();
      audioRecord.release();
    }
}