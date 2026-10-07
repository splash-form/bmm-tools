Result :=
   when
        ========================================================================
        molecular_subtype ∈
            {#luminal_B_HER2_negative, #triple_negative}
        ∧ (tnm_t ∈ {"1b", "1c"} ∨ tnm_n > 0)     -> #taxanes,
        ------------------------------------------------------------------------
        molecular_subtype = #luminal_A ∧
        (tnm_t ≥ 3 ∨ tnm_n ≥ 2 ∨ tnm_g ≥ 3)      -> #anthracyclines,
        ------------------------------------------------------------------------
        molecular_subtype = #luminal_B_HER2_positive ∧
        (tnm_t ∈ {"1b", "1c"} ∧ tnm_n = 0) ∨
        molecular_subtype = #HER2_positive ∧
        (tnm_t = "1b" ∧ tnm_n = 0)               -> #paditaxel_trastuzumab
        ========================================================================
    ;