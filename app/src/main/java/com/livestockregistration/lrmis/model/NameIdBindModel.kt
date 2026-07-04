package com.livestockregistration.lrmis.model

import java.io.Serializable
/**
 * A data class representing a model with an ID and a name.
 *
 * This class is used to store information about an item that has an associated ID and a name.
 *
 * @property id The unique identifier of the item.
 * @property name The name of the item.
 */
data class NameIdBindModel(val id: Int, val name: String) : Serializable
