package com.ravcube.jcube.lib.stream.web;

import com.ravcube.jcube.lib.stream.common.StreamCapacityExceededException;
import com.ravcube.jcube.lib.stream.sse.StreamRegistry;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.function.Supplier;

@RestController
@RequestMapping("$" + "{ravcube.stream.path:/streams}")
public final class StreamController {

    private final StreamRegistry registry;

    StreamController(StreamRegistry registry) {
        this.registry = registry;
    }

    @GetMapping(value = "/{resourceName}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribeResources(
            @PathVariable("resourceName") String resourceName,
            @RequestParam(name = "ids") List<String> resourceIds
    ) {
        return subscribe(() -> registry.subscribe(resourceName, resourceIds));
    }

    @GetMapping(value = "/{resourceName}/{resourceId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribeResource(
            @PathVariable("resourceName") String resourceName,
            @PathVariable("resourceId") String resourceId
    ) {
        return subscribe(() -> registry.subscribe(resourceName, List.of(resourceId)));
    }

    private static SseEmitter subscribe(Supplier<SseEmitter> action) {
        try {
            return action.get();
        } catch (StreamCapacityExceededException exception) {
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    exception.getMessage(),
                    exception
            );
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    exception.getMessage(),
                    exception
            );
        }
    }
}
