package com.livestream.proj.controller;

import com.livestream.proj.model.Stream;
import com.livestream.proj.model.User;
import com.livestream.proj.model.dto.ActiveStreamDTO;
import com.livestream.proj.repository.StreamRepository;
import com.livestream.proj.security.CustomUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.List;

@Controller
public class MainController {

    @Autowired
    private StreamRepository streamRepository;
    @GetMapping("")
    public String homePage(Model model)
    {
        List<ActiveStreamDTO> activeStreamDTOS = new ArrayList<ActiveStreamDTO>();
        for(Stream stream:streamRepository.findByActiveIsTrue() )
        {
            ActiveStreamDTO dto = new ActiveStreamDTO(stream);
            activeStreamDTOS.add(dto);

        }

        model.addAttribute("activeStreams",activeStreamDTOS);
        return "index";

    }

    @GetMapping("/pastStreams")
    public String pastStreams(Model model,@AuthenticationPrincipal Object principal)
    {
        CustomUserDetails customUserDetails = (CustomUserDetails) principal;
        User user = customUserDetails.getUser();
        List<Stream> streamList = streamRepository.findByUser(user);


        model.addAttribute("streamList",streamList);
        return "pastStreams";

    }
}
