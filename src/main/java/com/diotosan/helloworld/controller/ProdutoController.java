package com.diotosan.helloworld.controller;

import com.diotosan.helloworld.model.Produto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;



@RestController
public class ProdutoController {

    private ArrayList<Produto> database;

    public ProdutoController() {
        database = new ArrayList<>(){{
            add(new Produto(1, "produto1", 1234.0));
            add(new Produto(2, "produto2", 5678.0));
            add(new Produto(3, "produto3", 9112.0));
            add(new Produto(4, "produto4", 3345.0));
            add(new Produto(5, "produto5", 1786.0));
        }};
    }

    @GetMapping("/produtos")
    public ArrayList<Produto> getDatabase() {
        return database;
    }


    @GetMapping("/produtos/{id}")
    public ResponseEntity<Produto> getProdutoByID(@PathVariable int id){
        Produto prod = database.stream()
            .filter(produto -> produto.getId() == id)
            .findFirst()
            .orElse(null);

        if(prod != null){
            return ResponseEntity.ok(prod);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/produtos/sort")
    public List<Produto> getInOrder(@RequestParam(required = false) String order){
        if(order == null){
            return database;
        }else if(order.equals("asc")){
            return database.stream().sorted(Comparator.comparing(Produto::getPreco)).toList();
        }else if(order.equals("desc")){
            return database.stream().sorted(Comparator.comparing(Produto::getPreco).reversed()).toList();
        }
        return database;
    }

    @PostMapping("/produtos")
    public Produto addProduto(@RequestBody Produto novo){
        database.add(novo);
        return novo;
    }

    @PutMapping("/produtos/{id}")
    public Produto alterarProduto(@PathVariable int id, @RequestBody Produto novo){
        int posicao = IntStream.range(0, database.size())
                .filter(i -> database.get(i).getId() == id)
                .findFirst().orElse(-1);

        if(posicao >= 0) {
            database.set(posicao, novo);
            return novo;
        }
        return null;
    }

    @DeleteMapping("/produtos/{id}")
    public Produto excluirProduto(@PathVariable int id){
        Produto excluido = database.get(id - 1);
        database.removeIf(produto -> produto.getId() == id);

        return excluido;
    }
}
