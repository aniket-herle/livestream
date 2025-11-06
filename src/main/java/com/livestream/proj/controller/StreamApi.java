package com.livestream.proj.controller;

import com.livestream.proj.model.Stream;
import com.livestream.proj.model.dto.ActiveStreamDTO;
import com.livestream.proj.repository.StreamRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/streams")
public class StreamApi {

    @Autowired
    private StreamRepository streamRepository;

    @GetMapping("/activeStreams")
    public List<ActiveStreamDTO> getActiveStreams()
    {
        List<ActiveStreamDTO> activeStreamDTOS = new ArrayList<ActiveStreamDTO>();
        for(Stream stream:streamRepository.findByActiveIsTrue())
        {
            ActiveStreamDTO dto = new ActiveStreamDTO(stream);
            activeStreamDTOS.add(dto);

        }
        return activeStreamDTOS;
    }


    @CrossOrigin
    @PostMapping("/verify")
    public ResponseEntity<String> listAllHeaders2(HttpServletRequest request) {
        String streamKey = request.getParameter("name");
        if(streamKey == null)
        {
            return new ResponseEntity<String>("No Stream Key Found", HttpStatus.FORBIDDEN);

        }

        boolean valid = streamRepository.existsByStreamId(streamKey);

        if(valid || streamKey.equals("stream"))
        {
            //Set stream to active

            Stream stream = streamRepository.findByStreamId(streamKey);
            stream.setActive(true);
            Timestamp timestamp = new Timestamp(System.currentTimeMillis());
            stream.setStartTime(timestamp);
            streamRepository.save(stream);
            return new ResponseEntity<String>("Stream Key Validated", HttpStatus.OK);


        }
        return  new ResponseEntity<String>("Invalid Stream Key",HttpStatus.NOT_FOUND);
    }

    @CrossOrigin
    @PostMapping("/endStream")
    public ResponseEntity<String> endStream(HttpServletRequest request) {
        System.out.println("end Stream called");
        String streamKey = request.getParameter("name");
        if(streamKey == null)
        {
            return new ResponseEntity<String>("No Stream Key Found", HttpStatus.FORBIDDEN);

        }

        boolean valid = streamRepository.existsByStreamId(streamKey);

        if(valid || streamKey.equals("stream"))
        {
            //Set stream to active

            Stream stream = streamRepository.findByStreamId(streamKey);
            stream.setActive(false);
            streamRepository.save(stream);
            return new ResponseEntity<String>("Stream Key Validated and Stream Ended", HttpStatus.OK);


        }
        return  new ResponseEntity<String>("Invalid Stream Key",HttpStatus.NOT_FOUND);
    }

    @GetMapping("streamStatus/{streamId}")
    public ResponseEntity<String> streamStatus(@PathVariable String streamId)
    {
        Stream stream = streamRepository.findByStreamId(streamId);
        if(stream.getActive() == true)
        {
            return new ResponseEntity<>("Active",HttpStatus.OK);
        }else {
            return new ResponseEntity<>("Ended",HttpStatus.NOT_FOUND);
        }
    }
}
