package dev.isent;

import static dev.isent.StubServer.json;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.isent.models.Contact;
import dev.isent.models.ListContactsParams;
import dev.isent.models.ListParams;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PaginationTest {
  private StubServer server;

  @BeforeEach
  void start() throws Exception {
    server = new StubServer();
  }

  @AfterEach
  void stop() {
    server.close();
  }

  private static String page(boolean more, String... ids) {
    StringBuilder data = new StringBuilder();
    for (String id : ids) {
      if (data.length() > 0) {
        data.append(',');
      }
      data.append("{\"id\":\"")
          .append(id)
          .append("\",\"email\":\"")
          .append(id)
          .append("@example.com\"}");
    }
    return "{\"object\":\"list\",\"has_more\":" + more + ",\"data\":[" + data + "]}";
  }

  @Test
  void iteratesLazilyAcrossPagesWithTheLastIdAsCursor() {
    server.enqueue(json(200, page(true, "ct_1", "ct_2")));
    server.enqueue(json(200, page(true, "ct_3")));
    server.enqueue(json(200, page(false, "ct_4")));
    IsentClient client = server.client();
    AutoPager<Contact> pager =
        client.contacts().iterate(ListContactsParams.builder().limit(2).search("a").build());
    assertThat(server.requests).isEmpty();
    Iterator<Contact> it = pager.iterator();
    assertThat(it.next().id()).isEqualTo("ct_1");
    assertThat(server.requests).hasSize(1);
    List<String> rest = new ArrayList<>();
    it.forEachRemaining(c -> rest.add(c.id()));
    assertThat(rest).containsExactly("ct_2", "ct_3", "ct_4");
    assertThat(server.requests.stream().map(r -> r.query).collect(Collectors.toList()))
        .containsExactly(
            "limit=2&search=a", "limit=2&search=a&after=ct_2", "limit=2&search=a&after=ct_3");
    assertThatThrownBy(it::next).isInstanceOf(NoSuchElementException.class);
  }

  @Test
  void aStreamStopsFetchingWhenItHasEnough() {
    server.fallback(r -> json(200, page(true, "x_" + server.requests.size())));
    List<String> ids =
        server.client().emails().iterate().stream()
            .limit(3)
            .map(e -> e.id())
            .collect(Collectors.toList());
    assertThat(ids).containsExactly("x_1", "x_2", "x_3");
    assertThat(server.requests).hasSize(3);
  }

  @Test
  void anEmptyFirstPageEndsAndHasMoreWithoutDataEnds() {
    server.enqueue(json(200, page(true)));
    assertThat(server.client().suppressions().iterate()).isEmpty();
    assertThat(server.requests).hasSize(1);
  }

  @Test
  void startsAfterTheGivenCursor() {
    server.enqueue(json(200, page(false, "s_9")));
    List<Object> all = new ArrayList<>();
    server
        .client()
        .webhooks()
        .deliveries()
        .iterate("wh_1", ListParams.builder().after("s_8").build(), RequestOptions.none())
        .forEach(all::add);
    assertThat(all).hasSize(1);
    assertThat(server.last().path).isEqualTo("/v1/webhooks/wh_1/deliveries");
    assertThat(server.last().query).isEqualTo("after=s_8");
  }

  @Test
  void anErrorOnALaterPageIsThrownFromTheIterator() {
    server.enqueue(json(200, page(true, "b_1")));
    server.enqueue(json(404, "{\"name\":\"not_found\",\"message\":\"gone\"}"));
    Iterator<?> it = server.client().broadcasts().iterate().iterator();
    it.next();
    assertThatThrownBy(it::hasNext).isInstanceOf(IsentException.class).hasMessage("gone");
  }

  @Test
  void asyncForEachVisitsEveryItem() throws Exception {
    server.enqueue(json(200, page(true, "ct_1")));
    server.enqueue(json(200, page(false, "ct_2", "ct_3")));
    List<String> ids = new ArrayList<>();
    CompletableFuture<Void> done =
        server.client().async().contacts().iterate().forEach(c -> ids.add(c.id()));
    done.get(5, TimeUnit.SECONDS);
    assertThat(ids).containsExactly("ct_1", "ct_2", "ct_3");
  }

  @Test
  void asyncForEachFailsWithTheError() {
    server.enqueue(json(200, page(true, "ct_1")));
    server.enqueue(json(500, "{\"name\":\"internal_server_error\",\"message\":\"x\"}"));
    server.fallback(r -> json(500, "{\"name\":\"internal_server_error\",\"message\":\"x\"}"));
    CompletableFuture<Void> done = server.client().async().contacts().iterate().forEach(c -> {});
    assertThat(done).failsWithin(5, TimeUnit.SECONDS);
  }
}
