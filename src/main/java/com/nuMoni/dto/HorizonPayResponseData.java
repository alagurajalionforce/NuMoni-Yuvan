package com.nuMoni.dto;

import lombok.*;
import org.codehaus.jackson.annotate.JsonIgnore;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class HorizonPayResponseData {

    @JsonIgnore
    public String kudaNumber;
    public String username;
    public String aggregatorName;
    public String fullName;




}
