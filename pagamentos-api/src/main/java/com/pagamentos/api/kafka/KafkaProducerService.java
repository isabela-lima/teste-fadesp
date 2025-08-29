package com.pagamentos.api.kafka;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducerService {
  @Autowired
  private KafkaTemplate<String, String> kafkaTemplate;

  private static final String TOPIC = "pagamentos-status";

  public void enviarMensagemDeAtualizacao(String mensagem) {
    kafkaTemplate.send(TOPIC, mensagem);
  }
}
