package pl.portfolio.domain.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import pl.portfolio.domain.controller.dto.DictionaryListResponse;
import pl.portfolio.domain.model.*;
import pl.portfolio.domain.service.AccountService;
import pl.portfolio.domain.service.PositionService;
import pl.portfolio.domain.service.TransactionService;

import java.util.Arrays;

@Controller
@RequestMapping("/api/positionKind")
public class PositionKindController {

    @Autowired
    AccountService accountService;

    @Autowired
    PositionService positionService;

    @Autowired
    TransactionService transactionService;

    @GetMapping
    @RequestMapping("list")
    public ResponseEntity<DictionaryListResponse> list() {
        DictionaryListResponse list = DictionaryListResponse.forEnums(Arrays.asList(PositionKind.values()), "positionKind");
        return new ResponseEntity<>(list, HttpStatus.OK);
    }

}
