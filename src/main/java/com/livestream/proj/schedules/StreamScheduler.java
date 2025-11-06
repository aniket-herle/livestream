package com.livestream.proj.schedules;

import com.livestream.proj.model.Stream;
import com.livestream.proj.repository.StreamRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;

@Service
public class StreamScheduler {

    private static final Logger logger = LoggerFactory.getLogger(StreamScheduler.class);

    @Autowired
    StreamRepository streamRepository;

    private void spawnProcess(String streamKey) {
        String ffmpegPath = "\"C:\\Users\\Akki\\Desktop\\Ani\\Mini Project Java\\ffmpeg\\bin\\ffmpeg\"";
        String inputFilePath = "\"C:\\Users\\Akki\\Desktop\\Ani\\Mini Project Java\\proj\\Uploads\\Videos\\" + streamKey + ".mp4\"";
        String outputCommand = ffmpegPath + " -re -i " + inputFilePath + " -c:v libx264 -c:a aac -f flv rtmp://localhost/live/" + streamKey;

        new Thread(() -> {
            try {
                // Create a ProcessBuilder
                ProcessBuilder processBuilder = new ProcessBuilder(outputCommand.split("\\s+"));

                // Redirect error stream to output stream
                processBuilder.redirectErrorStream(true);

                // Start the process
                Process spawnedProcess = processBuilder.start();

                // Read the output of the process
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(spawnedProcess.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        logger.info(line);
                    }
                } catch (IOException e) {
                    logger.error("Error reading process output", e);
                }

                // Wait for the process to exit
                int exitCode = spawnedProcess.waitFor();
                logger.info("Process exited with code {}", exitCode);

            } catch (IOException | InterruptedException e) {
                logger.error("Error running FFmpeg process", e);
            }
        }).start();
    }

    @Scheduled(fixedRate = 60000)
    public void scheduleStreams() {
        logger.info("Scheduler executed");
        List<Stream> streamList = streamRepository.findStreamsScheduledForCurrentTime();
        for (Stream stream : streamList) {
            String streamId = stream.getStreamId();
            spawnProcess(streamId);
        }
    }
}
