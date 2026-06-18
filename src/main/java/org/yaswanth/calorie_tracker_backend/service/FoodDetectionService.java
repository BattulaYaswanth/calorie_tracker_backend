package org.yaswanth.calorie_tracker_backend.service;

import com.google.cloud.vision.v1.*;
import com.google.protobuf.ByteString;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.yaswanth.calorie_tracker_backend.utils.LabelResult;

import java.util.ArrayList;
import java.util.List;



@Service
public class FoodDetectionService {
    public List<LabelResult> detectLabels(MultipartFile file)
            throws Exception {

        ByteString imgBytes =
                ByteString.copyFrom(file.getBytes());

        Image img = Image.newBuilder()
                .setContent(imgBytes)
                .build();

        Feature feature = Feature.newBuilder()
                .setType(Feature.Type.LABEL_DETECTION)
                .build();

        AnnotateImageRequest request =
                AnnotateImageRequest.newBuilder()
                        .addFeatures(feature)
                        .setImage(img)
                        .build();

        List<AnnotateImageRequest> requests =
                new ArrayList<>();

        requests.add(request);

        try (ImageAnnotatorClient vision =
                     ImageAnnotatorClient.create()) {

            BatchAnnotateImagesResponse response =
                    vision.batchAnnotateImages(requests);

            List<LabelResult> labels =
                    new ArrayList<>();

            for (EntityAnnotation annotation :
                    response.getResponses(0)
                            .getLabelAnnotationsList()) {

                labels.add(
                        new LabelResult(
                                annotation.getDescription(),
                                annotation.getScore()
                        )
                );
            }

            return labels;
        }
    }
}