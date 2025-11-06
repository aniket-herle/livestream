package com.livestream.proj.controller;

import com.livestream.proj.model.Stream;
import com.livestream.proj.model.User;
import com.livestream.proj.repository.StreamRepository;
import com.livestream.proj.security.CustomUserDetails;
import jakarta.servlet.ServletContext;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URL;
import java.text.Format;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.UUID;



@Controller
@RequestMapping("/stream/")
public class StreamController {

    @Autowired
    ServletContext context;

    @Autowired
    private StreamRepository streamRepository;


    @GetMapping("/start")
    public String showStreamStart(Model model)
    {
        model.addAttribute("stream",new Stream());
        return "stream/start_stream";
    }

    @GetMapping("/scheduleStream")
    public String showScheduleStream(Model model)
    {
        model.addAttribute("stream",new Stream());
        return "stream/scheduleStream";
    }

    private static String sendPostRequestAndGetId(String apiUrl, String jsonBody) throws IOException {
        // Create URL object
        URL url = new URL(apiUrl);

        // Open a connection to the URL
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();

        // Set the request method to POST
        connection.setRequestMethod("POST");

        // Set headers
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("Accept", "application/json");

        // Enable input/output streams
        connection.setDoOutput(true);

        // Write the JSON body to the output stream
        try (DataOutputStream outputStream = new DataOutputStream(connection.getOutputStream())) {
            outputStream.writeBytes(jsonBody);
            outputStream.flush();
        }

        // Get the response code
        int responseCode = connection.getResponseCode();
        System.out.println("Response Code: " + responseCode);

        // Check if the response code is successful (HTTP status code 200)
        if (responseCode == HttpURLConnection.HTTP_OK) {
            // Read the response from the input stream
            try {
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                String line;
                StringBuilder response = new StringBuilder();
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                // Parse the JSON response
               JSONObject jsonResponse = new JSONObject(response.toString());

                // Extract the _id value
                return jsonResponse.getString("_id");
            }
            finally {
                // Close the connection
                connection.disconnect();
            }
        } else {
            // Handle the error response if needed
            System.out.println("Error Response: " + connection.getResponseMessage());
            return null; // or throw an exception
        }
    }
    @PostMapping("/startNew")
    @ResponseBody
    public RedirectView startNewStream(@ModelAttribute Stream stream, @AuthenticationPrincipal Object principal, @RequestParam("thumbnailFile") MultipartFile thumbnailFile, RedirectAttributes redirectAttributes) throws IOException {
        CustomUserDetails customUserDetails = (CustomUserDetails) principal;
        User user = customUserDetails.getUser();
        String uniqueId =  UUID.randomUUID().toString();
        String uniqueFilename = uniqueId + ".jpg"; // Assuming JPEG
        String apiUrl = "https://api.deadsimplechat.com/consumer/api/v1/chatroom/c3kVMFNN3/channel?auth=6c6f754a304b41584d7642314b756973364b6a684c6d4b6b6c4955526f795878494e666c4f586b584c69384332543636";
        String jsonBody = "{\"enabled\":true,\"notifyAllUsers\":false,\"channelName\":\"ChannelFor:-" + uniqueId+"\"}";
        String channelId = sendPostRequestAndGetId(apiUrl,jsonBody);
        System.out.println("The channel id which was returned is : "+channelId);
        String filePath = System.getProperty("user.dir") + "/Uploads" + File.separator + uniqueFilename;
        if (!thumbnailFile.isEmpty()) {


            // Try block to check    exceptions
            try {

                // Creating an object of FileOutputStream class
                FileOutputStream fout = new FileOutputStream(filePath);
                fout.write(thumbnailFile.getBytes());

                // Closing the connection
                fout.close();

            }

            // Catch block to handle exceptions
            catch (Exception e) {
                System.out.println("File upload error");
                System.out.println(e);
            }
        }

        stream.setStreamId(uniqueId);
        stream.setUser(user);
        stream.setActive(false);
        stream.setThumbnail(uniqueFilename);
        stream.setChannelId(channelId);
        streamRepository.save(stream);
        String localaddress;
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress("google.com", 80));
            localaddress = socket.getLocalAddress().getHostAddress();
        }
        redirectAttributes.addFlashAttribute("streamKey", uniqueId);
        redirectAttributes.addFlashAttribute("localAddress",localaddress);
        return new RedirectView("start");
    }

    @GetMapping("/test")
    public String testing()
    {
        return "stream/test";
    }

    @GetMapping("/view/{streamId}")
    public String showStream(@PathVariable String streamId,Model model)
    {
        Stream stream = streamRepository.findByStreamId(streamId);
        if(stream != null)
        {
            Date date = new Date(stream.getStartTime().getTime());
            Format formatter = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
            String startDateString = formatter.format(date);

            model.addAttribute("streamObj",stream);
            model.addAttribute("startTime",startDateString);

        }
        model.addAttribute("channelId",stream.getChannelId());
        model.addAttribute("streamId",streamId);
        return "stream/view";
    }


    //streamSchedulePost Handle
    @PostMapping("/startNewSchedule")
    @ResponseBody
    public RedirectView startNewSchedule(@ModelAttribute Stream stream, @AuthenticationPrincipal Object principal, @RequestParam("videoFile") MultipartFile videoFile,@RequestParam("thumbnailFile") MultipartFile thumbnailFile, RedirectAttributes redirectAttributes,@RequestParam("scheduleTime") String scheduleTime) throws IOException {
        CustomUserDetails customUserDetails = (CustomUserDetails) principal;
        User user = customUserDetails.getUser();
        String uniqueId =  UUID.randomUUID().toString();
        String uniqueFilename = uniqueId + ".jpg"; // Assuming JPEG
        String apiUrl = "https://api.deadsimplechat.com/consumer/api/v1/chatroom/c3kVMFNN3/channel?auth=6c6f754a304b41584d7642314b756973364b6a684c6d4b6b6c4955526f795878494e666c4f586b584c69384332543636";
        String jsonBody = "{\"enabled\":true,\"notifyAllUsers\":false,\"channelName\":\"ChannelFor:-" + uniqueId+"\"}";
        String channelId = sendPostRequestAndGetId(apiUrl,jsonBody);
        System.out.println("The channel id which was returned is : "+channelId);

        String filePath = System.getProperty("user.dir") + "/Uploads" + File.separator + uniqueFilename;

        String videoFilePath = System.getProperty("user.dir") + "/Uploads/Videos" + File.separator + uniqueId +".mp4";//Assuimg mp4

        if (!thumbnailFile.isEmpty()) {


            // Try block to check    exceptions
            try {

                // Creating an object of FileOutputStream class
                FileOutputStream fout = new FileOutputStream(filePath);
                fout.write(thumbnailFile.getBytes());

                // Closing the connection
                fout.close();

            }

            // Catch block to handle exceptions
            catch (Exception e) {
                System.out.println("File upload error");
                System.out.println(e);
            }
        }

        if (!videoFile.isEmpty()) {


            // Try block to check    exceptions
            try {

                // Creating an object of FileOutputStream class
                FileOutputStream fout = new FileOutputStream(videoFilePath);
                fout.write(videoFile.getBytes());

                // Closing the connection
                fout.close();

            }

            // Catch block to handle exceptions
            catch (Exception e) {
                System.out.println("File upload error");
                System.out.println(e);
            }
        }

        stream.setStreamId(uniqueId);
        stream.setUser(user);
        stream.setActive(false);
        stream.setThumbnail(uniqueFilename);
        stream.setChannelId(channelId);
        stream.setScheduled(true);

        //datetimeconvert here pls
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
        LocalDateTime localDateTime = LocalDateTime.parse(scheduleTime, formatter);
        Date date = java.sql.Timestamp.valueOf(localDateTime);
        stream.setStartTime(date);
        //
        streamRepository.save(stream);
        String localaddress;

//        redirectAttributes.addFlashAttribute("streamKey", uniqueId);

        return new RedirectView("start");
    }



}
