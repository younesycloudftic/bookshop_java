package com.cloudftic.bookshop_java.handlers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.sap.cds.ql.Select;
import com.sap.cds.ql.Update;
import com.sap.cds.services.handler.EventHandler;
import com.sap.cds.services.handler.annotations.On;
import com.sap.cds.services.handler.annotations.ServiceName;
import com.sap.cds.services.persistence.PersistenceService;

import cds.gen.catalogservice.CatalogService_;
import cds.gen.catalogservice.SubmitOrderContext;
import cds.gen.catalogservice.Books;
import cds.gen.catalogservice.Books_;

import java.util.List;

@Component
@ServiceName(CatalogService_.CDS_NAME)
public class CatalogServiceHandler implements EventHandler {
     @Autowired
     PersistenceService db;

     @On(event = SubmitOrderContext.CDS_NAME)
     public void submitOrder(SubmitOrderContext context) {

          Integer bookId = context.getBook();
          Integer quantity = context.getQuantity();
          var result = SubmitOrderContext.ReturnType.create();

          List<Books> books = db.run(
                    Select.from(Books_.class).where(b -> b.ID().eq(bookId))).listOf(Books.class);
          if (books.isEmpty()) {
               result.setStock(0);
               context.setResult(result);
               context.setCompleted();
               return;
          }

          Books book = books.get(0);
          int newStock = Math.max(book.getStock() - quantity, 0);

          book.setStock(newStock);

          db.run(Update.entity(Books_.class).data(book));
          result.setStock(newStock);
          context.setResult(result);
          context.setCompleted();

     }

}
